# Payflo — Project Notes

A Razorpay-style payment gateway backend built with Spring Boot — architecture walkthrough and interview reference.

---

## Table of Contents

1. [Project Overview & Tech Stack](#1-project-overview--tech-stack)
2. [Architecture & Package Structure](#2-architecture--package-structure)
3. [Domain Model & Entity Relationships](#3-domain-model--entity-relationships)
4. [Design Patterns & Strategies](#4-design-patterns--strategies)
5. [API Endpoints Implemented](#5-api-endpoints-implemented)
6. [Module: Merchant Onboarding & Auth](#6-module-merchant-onboarding--auth)
7. [Module: API Key Management](#7-module-api-key-management)
8. [Module: Order Lifecycle](#8-module-order-lifecycle)
9. [Module: Payment Processing](#9-module-payment-processing)
10. [Module: Payment Gateway Routing](#10-module-payment-gateway-routing)
11. [Module: Operations (Settlements, Webhooks, DLQ)](#11-module-operations)
12. [Module: Card Vault (PCI Tokenization)](#12-module-card-vault-pci-tokenization)
13. [State Machines](#13-state-machines)
14. [Input Validation Strategy](#14-input-validation-strategy)
15. [Error Handling](#15-error-handling)
16. [TODOs & Planned Work](#16-todos--planned-work)
17. [Interview Talking Points](#17-interview-talking-points)

---

## 1. Project Overview & Tech Stack

**Payflo** is a payment gateway platform (similar to Razorpay/Stripe) that enables merchants to accept payments from their customers. It handles the full payment lifecycle: merchant onboarding, order creation, payment initiation, gateway routing, refunds, settlements, and webhook delivery.

### Tech Stack

| Layer | Technology | Why |
|-------|-----------|-----|
| Framework | Spring Boot 4.1.0 | Enterprise-grade Java framework, convention over configuration |
| Language | Java 21 | Latest LTS, records, sealed classes, pattern matching |
| Database | PostgreSQL | ACID compliance critical for financial data; JSONB for flexible metadata |
| ORM | Spring Data JPA / Hibernate | Derived queries, auditing, transaction management |
| Mapping | MapStruct 1.6.3 | Compile-time DTO↔Entity mapping, zero reflection overhead |
| Boilerplate | Lombok | @Builder, @Getter, @RequiredArgsConstructor |
| Validation | Jakarta Validation (Hibernate Validator) | Declarative bean validation with annotations |
| Serialization | Jackson | JSON processing for API request/response |
| Build | Maven | Dependency management, annotation processor chaining (Lombok → MapStruct) |

> **Maven compiler config note:** The `pom.xml` chains Lombok and MapStruct annotation processors via `lombok-mapstruct-binding`. This is required because Lombok generates getters/setters at compile time, and MapStruct needs those to exist before it generates mapper implementations. The order matters.

---

## 2. Architecture & Package Structure

The project follows a **modular monolith** architecture, organized by business domain (not by technical layer). Each module owns its entities, DTOs, repositories, services, controllers, and mappers.

```
com.payflo.payflo
├── common/                    ← Shared kernel
│   ├── entity/                  BaseEntity, Money (Value Object)
│   ├── enums/                   All domain enums (11 enums)
│   ├── exception/               Global exception handling
│   └── util/                    RandomizerUtil
├── merchant/                  ← Merchant domain
│   ├── controller/              AuthController, ApiKeyController
│   ├── dto/request/             MerchantSignUpRequest, CreateApiKeyRequest
│   ├── dto/response/            MerchantResponse, ApiKeyResponse, ApiKeyCreatedResponse
│   ├── entity/                  Merchant, AppUser, ApiKey, Customer, MerchantWebhookConfig
│   ├── mapper/                  MerchantMapper, ApiKeyMapper (MapStruct)
│   ├── repository/              JPA repositories
│   └── service/                 Interface + impl (AuthService, ApiKeyService)
├── payment/                   ← Payment domain
│   ├── controller/              OrderController, PaymentController
│   ├── dto/                     Request & response records
│   ├── entity/                  OrderRecord, Payment, PaymentTransitionLog, Refund
│   ├── gateway/                 PaymentAdapter interface + router + adapters
│   ├── mapper/                  OrderMapper, PaymentMapper
│   ├── repository/              JPA repositories
│   └── service/                 Interface + impl (OrderService, PaymentService)
├── operations/                ← Ops domain (settlements, webhooks)
│   └── entity/                  Settlement, SettlementPayment, WebhookEvent, DlqEvent
└── vault/                     ← PCI card vault
    └── entity/                  VaultCard, CardToken
```

### Layered Architecture Within Each Module

```
Controller → Service Interface → Service Impl → Repository
                  ↕                    ↕
             DTO (records)     Entity + Mapper (MapStruct)
```

Each layer has a clear responsibility:

- **Controller:** HTTP binding, validation trigger (`@Valid`), status codes
- **Service Interface:** Contract definition — enables mocking in tests and future decoration
- **Service Impl:** Business logic, transaction boundaries (`@Transactional`)
- **Repository:** Data access via Spring Data JPA derived queries
- **Mapper:** MapStruct interfaces for DTO↔Entity conversion at compile time

---

## 3. Domain Model & Entity Relationships

### Entities

| Entity | Description |
|--------|-------------|
| **Merchant** | Central tenant entity. Holds KYC info (GST, PAN), settlement bank details, status lifecycle. |
| **AppUser** | Users who operate the merchant dashboard. Many-to-one with Merchant. Roles: OWNER, ADMIN, TEAM. |
| **ApiKey** | Merchant's API credentials. Supports sandbox/production environments, rotation with grace period. |
| **Customer** | End-user who pays. Scoped per merchant. Supports soft-delete (deletedAt). |
| **OrderRecord** | A payment intent created by merchant. Has amount (Money VO), expiry, receipt for reconciliation. |
| **Payment** | An actual payment attempt against an order. Tracks method, status, refunded amount, bank ref. |
| **PaymentTransitionLog** | Audit trail: every status change on a Payment is logged with from→to status, event, actor, timestamp. |
| **Refund** | Partial or full refund against a payment. Own lifecycle: PENDING → PROCESSING → PROCESSED/FAILED. |
| **Settlement** | Batch payout to merchant's bank. Tracks gross, refund, GST, fee, net amounts as embedded Money VOs. |
| **SettlementPayment** | Join table (composite key) linking settlements to payments. Many-to-many. |
| **WebhookEvent** | Outbound webhook delivery. Retry-aware: tracks attempts, nextRetryAt, response code, delivered status. |
| **DlqEvent** | Dead Letter Queue for webhooks that exhausted retries. Supports manual replay (replayedAt). |
| **VaultCard** | PCI-compliant card storage. Stores encrypted PAN + DEK (envelope encryption), only exposes last4/BIN. |
| **CardToken** | Tokenized reference to a VaultCard. Scoped to customer+merchant. Supports revocation. |

### Key Relationships

```
Merchant 1──* AppUser          (a merchant has many users)
Merchant 1──* ApiKey            (per-environment API keys)
Merchant 1──* Customer          (customers scoped to merchant)
Merchant 1──* MerchantWebhookConfig

Merchant 1──* OrderRecord       (via merchantId FK, not JPA relation)
OrderRecord 1──* Payment        (multiple payment attempts per order)
Payment 1──* PaymentTransitionLog  (audit log)
Payment 1──* Refund             (partial/full refunds)

Settlement *──* Payment         (via SettlementPayment join table)
WebhookEvent 1──1 DlqEvent      (failed webhook → DLQ)

VaultCard 1──* CardToken        (one card, many tokens per customer+merchant)
```

---

## 4. Design Patterns & Strategies

### Strategy Pattern — Payment Gateway Routing

> *"How do we route a payment to UPI vs Card vs NetBanking without a giant if-else?"*

The `PaymentAdapter` interface defines a single method: `initiate(PaymentRequest)`. Each payment method has its own adapter implementation (`UpiPaymentAdapter`, `CardPaymentAdapter`, `NetBankingAdapter`). The `PaymentGatewayRouter` holds a `Map<PaymentMethod, PaymentAdapter>` injected via Spring config and dispatches by looking up the payment method at runtime. Adding a new payment method = one new class + one map entry. Zero changes to existing code.

```java
// PaymentAdapterConfig.java — wires strategies into the map
@Bean
Map<PaymentMethod, PaymentAdapter> paymentAdapters() {
    return Map.of(
        PaymentMethod.CARD, new CardPaymentAdapter(),
        PaymentMethod.UPI,  new UpiPaymentAdapter(),
        ...
    );
}
```

**Tags:** `Open/Closed Principle` · `GoF Strategy` · `Spring @Configuration`

---

### Value Object — Money

> *"Never pass raw int amounts around — currency mismatches cause real production bugs."*

`Money` is a JPA `@Embeddable` value object that pairs `amountUnits` (in smallest denomination, e.g. paise) with a `currency` code. It enforces currency-match checks on `add()` and `subtract()` — you literally cannot add INR to USD. It's embedded directly into entities (OrderRecord, Payment, Refund, Settlement) rather than stored as separate columns, keeping the invariant co-located with the data.

**Tags:** `DDD Value Object` · `@Embeddable` · `Immutable`

---

### Mapped Superclass — BaseEntity (Auditing)

> *"Every table needs createdAt/updatedAt. Don't copy-paste it into 14 entities."*

`BaseEntity` is a `@MappedSuperclass` with `@CreatedDate` and `@LastModifiedDate`, powered by `@EnableJpaAuditing` on the application class. Every entity extends it and gets automatic timestamp management — Hibernate fills these on persist and update, no manual `LocalDateTime.now()` calls needed.

**Tags:** `JPA Auditing` · `@MappedSuperclass` · `DRY`

---

### Repository Pattern — Spring Data JPA

> *"Derived query methods generate SQL at startup. Zero boilerplate DAO code."*

Each repository interface extends `JpaRepository<Entity, UUID>`. Query methods like `findByMerchant_Id()`, `findByIdAndMerchantId()`, and `existsByMerchantIdAndReceipt()` are derived from method names. The underscore in `findByOrderRecord_Id()` traverses the `orderRecord` relationship to query by the related entity's ID.

**Tags:** `Spring Data Derived Queries` · `Repository Pattern`

---

### DTO Pattern with Java Records + MapStruct

> *"Never expose JPA entities to the API layer. Records are immutable and concise."*

Request and response DTOs are Java `record` types (immutable, auto-generated equals/hashCode/toString). MapStruct interfaces (`@Mapper(componentModel = SPRING)`) generate the conversion code at compile time — no reflection, no runtime cost. Field name mismatches are handled via `@Mapping` annotations (e.g., `payment.status` → `paymentStatus`).

**Tags:** `MapStruct` · `Java Records` · `Compile-time Codegen`

---

### Global Exception Handling — @RestControllerAdvice

> *"Centralize error formatting. No try-catch in every controller."*

`GlobalExceptionHandler` catches domain exceptions and maps them to structured `ErrorResponse` records with error codes, descriptions, and timestamps. Custom exceptions carry their own error code (`DuplicateResourceException`, `ResourceNotFoundException`, `BusinessRuleViolationException`). The response uses `@JsonInclude(NON_NULL)` to omit empty fields.

**Tags:** `@RestControllerAdvice` · `Centralized Error Handling`

---

### Composite Key — SettlementPaymentId

> *"A settlement-to-payment link is uniquely identified by both IDs together."*

`SettlementPaymentId` is an `@Embeddable` composite key combining `settlementId` + `paymentId`. Used with `@EmbeddedId` and `@MapsId` to create a JPA-managed join table without a synthetic primary key.

**Tags:** `@EmbeddedId` · `@MapsId` · `Composite PK`

---

### Envelope Encryption — Card Vault

> *"PCI DSS: card numbers must be encrypted at rest. Envelope encryption lets you rotate keys without re-encrypting all cards."*

`VaultCard` stores `encryptedPan` (the card number encrypted with a per-card Data Encryption Key) and `encryptedDek` (the DEK encrypted with a master Key Encryption Key). To decrypt: unwrap the DEK with the KEK, then decrypt the PAN with the DEK. Only `lastFour` and `bin` are stored in cleartext for display/routing.

**Tags:** `Envelope Encryption` · `PCI DSS` · `Tokenization`

---

### API Key Rotation with Grace Period

> *"Rotating a key shouldn't break live integrations instantly."*

When an API key is rotated, the old secret hash is moved to `previousKeySecretHash` and a `gracePeriodEndsAt` (24 hours) is set. During the grace period, both old and new secrets are valid. This allows merchants to deploy the new key without downtime. The key format encodes the environment: `pfl_sandbox_...` or `pfl_production_...`.

**Tags:** `Zero-Downtime Rotation` · `Grace Period`

---

### Event Sourcing Lite — PaymentTransitionLog

> *"For financial audit: know every state transition, who triggered it, and when."*

Every payment status change is recorded as an immutable log entry with `fromStatus`, `event` (what triggered it), `toStatus`, `actor` (system/user), and `occurredAt`. This isn't full event sourcing (the Payment entity is still the source of truth), but it provides a complete audit trail for compliance.

**Tags:** `Audit Trail` · `Event Log` · `Financial Compliance`

---

### Dead Letter Queue Pattern — DlqEvent

> *"Webhooks that fail after all retries shouldn't be silently lost."*

`WebhookEvent` tracks retry attempts, next retry time, and last response. When retries are exhausted (`status = DEAD`), the event is moved to `DlqEvent` with the final error and full payload snapshot. DLQ events support manual replay via `replayedAt`.

**Tags:** `DLQ Pattern` · `Retry with Backoff` · `Observability`

---

### Multi-tenancy via Merchant Scoping

> *"Every query must be scoped to the authenticated merchant. Data leaks between merchants = game over."*

All data-access queries include `merchantId` as a filter. The repository method `findByIdAndMerchantId()` ensures a merchant can only access their own orders. The `ApiKeyServiceImpl.revoke()` method verifies the key belongs to the requesting merchant before disabling it. This is the shared-database multi-tenancy model.

**Tags:** `Multi-tenancy` · `Row-level Isolation`

---

## 5. API Endpoints Implemented

| Method | Endpoint | Description | Status |
|--------|----------|-------------|--------|
| POST | `/v1/auth/signup` | Register a new merchant + owner user | Done |
| POST | `/v1/merchants/{id}/api-keys` | Create API key for environment | Done |
| GET | `/v1/merchants/{id}/api-keys` | List merchant's API keys | Done |
| DELETE | `/v1/merchants/{id}/api-keys/{keyId}` | Revoke (soft-disable) an API key | Done |
| POST | `/v1/merchants/{id}/api-keys/{keyId}/rotate` | Rotate key with 24h grace period | Done |
| POST | `/v1/orders` | Create a new payment order | Done |
| POST | `/api/v1/payments` | Initiate a payment against an order | Done |

---

## 6. Module: Merchant Onboarding & Auth

### Signup Flow

1. Validate request (name, email, GST regex, PAN regex, IFSC regex, bank account number)
2. Check duplicate email via `merchantRepository.existsByEmail()`
3. Create Merchant entity (status = `PENDING_KYC`) via MapStruct
4. Create AppUser (role = `OWNER`) linked to merchant
5. Return merchant response (excludes sensitive fields like bank details)

The entire operation is `@Transactional` — if user creation fails, the merchant is rolled back too.

### Merchant Status Lifecycle

```
PENDING_KYC → ACTIVE → SUSPENDED
```

### Input Validation Highlights

- **GST:** `\d{2}[A-Z]{5}\d{4}[A-Z]{1}[1-9A-Z]{1}Z[0-9A-Z]{1}` — validates Indian GST format
- **PAN:** `[A-Z]{5}\d{4}[A-Z]` — 10-char alphanumeric Indian PAN
- **IFSC:** `[A-Z]{4}0[A-Z0-9]{6}` — 5th character always 0
- **Contact:** exactly 10 digits
- **Website URL:** must start with http(s)://, valid TLD

---

## 7. Module: API Key Management

### Key Structure

```
Key ID format:  pfl_{environment}_{24-char-base64}
                e.g. pfl_sandbox_a8Kj2mNx9pQr...

Secret:         48-byte base64-encoded random (SecureRandom)
Storage:        SHA-256 hex digest of the secret (one-way)
```

### Operations

- **Create:** Generates keyId + rawSecret, stores SHA-256 hash, returns raw secret once (never stored/retrievable again)
- **List:** Returns key metadata only (no secrets) — id, keyId, environment, enabled, createdAt, lastUsedAt
- **Revoke:** Soft-disable via `enabled = false`. Dirty-checking in Hibernate persists without explicit `save()` inside a transaction
- **Rotate:** Old hash → `previousKeySecretHash`, new secret generated, 24h grace period set. Disabled keys cannot be rotated (guard clause)

### Security Decisions

- `SecureRandom` for all token generation (cryptographically strong)
- Key ID is a prefix identifier, secret is the authentication credential — like Stripe's `sk_live_...`
- Composite index on `(merchant_id, environment, enabled)` for efficient key lookup

---

## 8. Module: Order Lifecycle

### What is an Order?

An Order (called `OrderRecord` to avoid the SQL reserved word) is a **payment intent**. The merchant creates it with an amount and an optional `receipt` (their own order ID for reconciliation). It expires after a configurable timeout (default 30 minutes via `@Value`).

### Business Rules Implemented

- **Duplicate receipt guard:** `existsByMerchantIdAndReceipt()` prevents two orders with the same receipt per merchant → throws `DuplicateResourceException`
- **Cancellation guard:** Cannot cancel an order that's already `PAID` or `CANCELLED` → throws `BusinessRuleViolationException`
- **Expiry:** Custom or default (30 min) — configurable via `payment.order.default-expiration-minutes` property
- **Attempt counter:** Tracks how many payment attempts were made against this order
- **Notes:** Stored as JSONB — arbitrary merchant metadata (e.g., line items, customer notes)

### Order Status Machine

```
CREATED → ATTEMPTED → PAID
CREATED → CANCELLED
ATTEMPTED → CANCELLED
```

### Service-level Transactional Strategy

Class-level `@Transactional(readOnly = true)` with method-level `@Transactional` overrides for writes. Read-only transactions enable Hibernate optimizations (no dirty checking, possible read replica routing).

---

## 9. Module: Payment Processing

### Payment Initiation Flow

1. Look up the order, verify it belongs to the merchant
2. Validate order is in a payable state (`CREATED` or `ATTEMPTED`)
3. Transition order status to `ATTEMPTED`, increment attempt counter
4. Create Payment entity (status = `CREATED`) with the order's amount
5. Build a `PaymentRequest` DTO and route to the appropriate gateway adapter

### Payment Entity Design

- **Idempotency key:** Prevents duplicate charges if the merchant retries a request
- **Method details:** JSONB column for method-specific data (card last4, UPI VPA, bank name, etc.)
- **Refunded amount:** Tracked as a separate embedded Money with `@AttributeOverrides` to disambiguate columns from the payment amount
- **Error tracking:** `errorCode` + `errorMessage` for failed payments

---

## 10. Module: Payment Gateway Routing

This is the **Strategy Pattern** in action:

```java
// Interface — one method, all adapters implement it
public interface PaymentAdapter {
    void initiate(PaymentRequest request);
}

// Router — selects the right strategy at runtime
@Component
public class PaymentGatewayRouter {
    private final Map<PaymentMethod, PaymentAdapter> adapters;

    public void initiate(PaymentRequest request) {
        PaymentAdapter adapter = adapters.get(request.paymentMethod());
        if (adapter == null) throw new IllegalArgumentException(...);
        adapter.initiate(request);
    }
}

// Config — wires enum → adapter mapping
@Configuration
public class PaymentAdapterConfig {
    @Bean
    Map<PaymentMethod, PaymentAdapter> paymentAdapters() {
        return Map.of(
            PaymentMethod.CARD, new CardPaymentAdapter(),
            PaymentMethod.NETBANKING, new NetBankingAdapter(),
            PaymentMethod.UPI, new UpiPaymentAdapter()
        );
    }
}
```

### Why this works well in interviews

- Classic GoF pattern with a real-world motivation
- Adding Wallets/EMI/PayLater = one new class + one map entry (Open/Closed)
- Spring manages the lifecycle; the map is injected via constructor
- Easy to test: mock one adapter, test the router logic

---

## 11. Module: Operations

### Settlement

Batch payouts to merchant's bank account. Each settlement aggregates multiple captured payments and computes:

```
netAmount = grossAmount - refundAmount - feeAmount - gstAmount
```

All five monetary fields are embedded `Money` value objects with `@AttributeOverrides` to give each its own DB columns (e.g., `gross_amount_units`, `fee_amount_currency`).

Settlement → Payment is a many-to-many via `SettlementPayment` join table with a composite key.

### Webhook Delivery System

Designed for reliability:

- `WebhookEvent`: stores event type, JSON payload, target URL, HMAC signature, delivery status
- Retry-aware: `attempts` counter, `nextRetryAt` for exponential backoff, `lastResponseCode` for debugging
- Status lifecycle: `PENDING → DELIVERED` or `PENDING → FAILED → DEAD`
- Dead events move to `DlqEvent` with the full payload preserved and a `replayedAt` field for manual recovery

### MerchantWebhookConfig

Per-merchant webhook configuration: target URL, shared secret (for HMAC signature verification), event type filter, enable/disable toggle. Indexed on `(merchant_id, enabled)`.

---

## 12. Module: Card Vault (PCI Tokenization)

### Architecture

```
┌─────────────┐
│  VaultCard   │  Stores encrypted card data
│  ──────────  │
│  lastFour    │  ← cleartext (for display)
│  bin         │  ← cleartext (for routing: Visa/Mastercard/RuPay)
│  encryptedPan│  ← AES-encrypted with per-card DEK
│  encryptedDek│  ← DEK encrypted with master KEK
│  brand       │
│  expiryMonth │
│  expiryYear  │
│  cardHolder  │
│  deletedAt   │  ← soft delete
└──────┬──────┘
       │ 1:N
┌──────┴──────┐
│  CardToken   │  Tokenized reference
│  ──────────  │
│  token       │  ← opaque string, unique
│  customer    │  ← scoped to customer
│  merchant    │  ← scoped to merchant
│  revokedAt   │  ← token lifecycle
└─────────────┘
```

### Key Concepts for Interviews

- **Envelope Encryption:** Two-layer encryption. PAN encrypted with DEK (per-card), DEK encrypted with KEK (master). Rotating KEK means re-encrypting DEKs, not re-encrypting all PANs.
- **Tokenization:** Merchants never see card numbers. They get an opaque token that maps back to the card internally. Token is scoped to customer+merchant.
- **BIN (Bank Identification Number):** First 6 digits of card — identifies issuing bank and card network. Stored in cleartext for routing decisions.
- **Soft Delete:** Cards use `deletedAt`; tokens use `revokedAt`. Data isn't physically deleted for compliance.

---

## 13. State Machines

### Payment Status Lifecycle

```
CREATED
  ↓ AUTHORIZE_ATTEMPT
AUTHORIZING
  ├── AUTHORIZE_SUCCESS → AUTHORIZED
  │                         ├── CAPTURE_REQUEST → CAPTURING
  │                         │                      ├── CAPTURE_SUCCESS → CAPTURED
  │                         │                      └── CAPTURE_FAILURE → AUTHORIZED
  │                         ├── CAPTURE_TIMEOUT → AUTH_EXPIRED
  │                         └── CANCEL → CANCELLED
  └── AUTHORIZE_FAILURE → FAILED

CAPTURED
  ├── REFUND_INIT + REFUND_COMPLETE → REFUNDED (full)
  ├── REFUND_INIT + REFUND_COMPLETE → PARTIALLY_REFUNDED
  └── SETTLE → SETTLED
```

### Payment Events (Triggers)

| Event | Meaning |
|-------|---------|
| `AUTHORIZE_ATTEMPT` | Payment sent to gateway for authorization |
| `AUTHORIZE_SUCCESS` | Gateway confirmed funds are held |
| `AUTHORIZE_FAILURE` | Authorization declined by bank/gateway |
| `CAPTURE_REQUEST` | Merchant requests to capture the held funds |
| `CAPTURE_SUCCESS` | Funds debited from customer's account |
| `CAPTURE_FAILURE` | Capture failed (e.g., auth expired) |
| `CAPTURE_TIMEOUT` | Authorization expired before capture |
| `REFUND_INIT` | Refund initiated |
| `REFUND_COMPLETE` | Refund processed by bank |
| `SETTLE` | Payment included in merchant settlement |
| `CANCEL` | Payment voided before capture |

### Two-Phase Payment (Authorize → Capture)

This is the standard payment industry model. Authorization **holds** funds on the customer's card. Capture **transfers** those funds. This separation allows:

- Merchants to verify stock/availability before charging
- Pre-authorization for hotel bookings, car rentals
- Auth expiry handling (typically 5-7 days)

---

## 14. Input Validation Strategy

Validation is done at the **trust boundary** (controller layer) using Jakarta Bean Validation annotations on request DTOs:

| Annotation | Usage |
|-----------|-------|
| `@NotNull` | Required fields (amount, email, orderId) |
| `@NotBlank` | Non-empty strings (businessName, contactNumber) |
| `@Email` | Email format validation |
| `@Size` | String length bounds (name: 1-100, password: min 8) |
| `@Pattern` | Regex for GST, PAN, IFSC, phone, URL formats |
| `@Valid` | On controller `@RequestBody` — triggers validation |

Business rule validation (order state, duplicate check, key rotation guard) happens in the **service layer** and throws domain-specific exceptions.

---

## 15. Error Handling

### Exception Hierarchy

```
RuntimeException
├── ResourceNotFoundException        → 404 NOT_FOUND
│     fields: resourceName, identifier
├── DuplicateResourceException       → 409 CONFLICT
│     fields: errorCode, message
├── BusinessRuleViolationException   → (needs handler — currently unhandled)
│     fields: errorCode, message
└── IllegalArgumentException         → (gateway: no adapter found)
    IllegalStateException            → (rotate disabled key)
```

### ErrorResponse Structure

```json
{
  "errorCode": "MERCHANT_ALREADY_EXISTS",
  "errorDescription": "Merchant with email x@y.com already exists",
  "timestamp": "2026-09-29T22:00:00",
  "fieldErrors": null
}
```

The `ErrorResponse` is a Java `record` with a factory method `ErrorResponse.of()` and supports field-level validation errors for form submissions.

---

## 16. TODOs & Planned Work

| Area | What | Why |
|------|------|-----|
| Auth | Password hashing (BCrypt) | Currently stored in plain text — marked as TODO in code |
| Auth | JWT/session-based authentication | Merchant ID is hardcoded in controllers |
| API Keys | BCrypt instead of SHA-256 for key secret hash | SHA-256 is fast to brute-force; BCrypt adds work factor |
| Payments | Return proper PaymentResponse from `initiatePayment()` | Currently returns null |
| Payments | Idempotency key generation/validation | Field exists on entity but not used in flow |
| Gateway | Actual gateway adapter implementations | UPI/Card/NetBanking adapters are stubs |
| Events | Kafka event publishing on order creation | Marked as TODO in OrderServiceImpl |
| Webhooks | Webhook dispatch service | Entities modeled, no service/controller yet |
| Settlements | Settlement batch processing | Entities modeled, no service/controller yet |
| Vault | Encryption/decryption service | Entities modeled, no crypto implementation yet |
| Refunds | Refund API + service | Entity modeled, no service/controller yet |
| Exception | Handler for BusinessRuleViolationException | Exception class exists but no @ExceptionHandler registered |

---

## 17. Interview Talking Points

### System Design: "Design a Payment Gateway"

- **Order → Payment separation:** An order is the intent, payments are attempts. One order can have multiple failed payment attempts before one succeeds. This is how Razorpay/Stripe work.
- **Two-phase payments (Auth → Capture):** Authorization holds funds, capture transfers them. Supports hotel bookings, pre-orders, verification charges.
- **Idempotency:** Payment entity has an idempotency key. The merchant sends the same key on retries; the system returns the existing payment instead of creating a duplicate charge.
- **Multi-tenancy:** Every query is scoped by merchantId. Repository methods like `findByIdAndMerchantId()` prevent cross-tenant data access.

### "Tell me about a design pattern you used and why"

**Strategy Pattern for payment routing.** The problem: different payment methods (UPI, Card, NetBanking) have completely different gateway flows. A naive if-else chain would violate Open/Closed principle and grow linearly. Instead, we defined a `PaymentAdapter` interface and a `PaymentGatewayRouter` that selects the right adapter from a `Map<PaymentMethod, PaymentAdapter>`. Adding a new payment method requires zero changes to existing code — just a new adapter class and one line in the config. The map is injected by Spring, so the router doesn't even know which adapters exist at compile time.

### "How do you handle sensitive data like card numbers?"

**Envelope Encryption + Tokenization.** Card PANs are encrypted with a per-card DEK (Data Encryption Key), and the DEK is encrypted with a master KEK (Key Encryption Key). Only `lastFour` and `bin` are stored in cleartext. Merchants never see card numbers — they interact through opaque tokens scoped to customer+merchant. Key rotation means re-encrypting DEKs (small), not re-encrypting all PANs (expensive). Soft-delete on cards and revocation on tokens for compliance.

### "How do you ensure data consistency in financial operations?"

- **@Transactional:** Merchant signup creates both Merchant and AppUser atomically — if either fails, both roll back
- **Read-only transactions:** Class-level `@Transactional(readOnly=true)` on OrderServiceImpl optimizes read paths; write methods override with `@Transactional`
- **Money Value Object:** Currency mismatch throws at the domain level — impossible to accidentally add INR to USD
- **Audit trail:** PaymentTransitionLog records every state change for regulatory compliance
- **Database constraints:** Unique constraints (email, keyId), NOT NULL, column lengths, and JSONB for flexible metadata

### "How do you handle webhook reliability?"

**Retry + DLQ pattern.** Each webhook event tracks attempt count, next retry time, and last response. Failed deliveries are retried with backoff. After exhausting retries (status = DEAD), the event is moved to a Dead Letter Queue with the full payload preserved. DLQ events support manual replay. Webhook signatures (HMAC) let merchants verify the webhook came from us, not an attacker.

### "Why use MapStruct instead of ModelMapper / manual mapping?"

- **Compile-time codegen:** MapStruct generates plain Java at build time. Zero reflection, zero runtime cost. ModelMapper uses reflection and is slower.
- **Type safety:** If a field is renamed in the entity but not the DTO, the build fails immediately — not at runtime.
- **Lombok integration:** The `lombok-mapstruct-binding` ensures Lombok generates getters before MapStruct reads them. Order is configured in the Maven compiler plugin's annotation processor paths.
- **Clean interfaces:** A mapper is a one-line interface method. MapStruct generates the implementation class (e.g., `MerchantMapperImpl`) at compile time.

### "What's the difference between your domain model and your API model?"

Entities are JPA-managed objects with relationships, audit fields, and database concerns (`@Column`, `@Index`, `@ManyToOne`). DTOs are Java `record` types — immutable, no JPA annotations, shaped for the API consumer. Example: `Payment` entity has `orderRecord` (a JPA relationship), but `PaymentResponse` has `orderId` (a flat UUID). `ApiKeyCreatedResponse` returns the raw secret once; `ApiKeyResponse` (for listing) never includes it. `MerchantResponse` excludes bank details that `Merchant` entity stores. This separation prevents accidental data leaks and decouples API stability from schema evolution.

### "How would you scale this?"

- **Database indexing:** Already in place — composite indexes on (merchant_id, environment, enabled), per-entity merchant_id indexes for tenant-scoped queries
- **Read replicas:** `@Transactional(readOnly=true)` enables Spring to route reads to replicas
- **Event-driven:** Kafka planned for order events — decouples payment processing from order creation
- **Horizontal scaling:** Stateless controllers, all state in PostgreSQL — any instance can handle any request
- **JSONB for metadata:** Notes, method details, webhook payloads stored as JSONB — flexible without schema migrations
