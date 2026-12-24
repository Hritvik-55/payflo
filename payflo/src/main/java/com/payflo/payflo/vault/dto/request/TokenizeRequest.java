package com.payflo.payflo.vault.dto.request;

import com.payflo.payflo.vault.validation.ExpiryYear;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.LuhnCheck;

import java.util.UUID;

public record TokenizeRequest(
        @NotBlank(message = "PAN is required")
        @LuhnCheck(message = "Invalid card number")
        @Pattern(regexp = "^[0-9]{13,19}$", message = "PAN must be between 13 and 19 digits")
        String pan,
        @NotBlank(message = "CVV is required")
        @Pattern(regexp = "^[0-9]{3,4}$", message = "CVV must be 3 or 4 digits")
        String cvv,
        @NotNull(message = "Expire month is required")
        @Min(value = 1, message = "Expiry month must be between 1 and 12")
        Integer expireMonth,
        @NotNull(message = "Expire year is required")
        @ExpiryYear
        Integer expireYear,
        @NotBlank(message = "Customer ID is required")
        UUID customerId,
        @Size(min = 6, max = 20, message = "Card holder name must be between 6 and 20 characters")
        String cardHolderName
) {
}
