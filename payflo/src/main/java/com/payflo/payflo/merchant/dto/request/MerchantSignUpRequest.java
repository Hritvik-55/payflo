package com.payflo.payflo.merchant.dto.request;

import com.payflo.payflo.common.enums.BusinessType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MerchantSignUpRequest {
    @NotNull(message = "Name is required")
    @Size(min = 1, max = 100, message = "Name must be between 1 and 100 characters")
    private String name;
    @NotBlank(message = "Business name is required")
    @Size(max = 100, message = "Business name must be at most 100 characters")
    private String businessName;
    @Email
    @NotNull(message = "Email is required")
    private String email;
    @NotNull(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters long")
    private String password;
    @NotBlank(message = "Contact number is required")
    @Pattern(regexp = "\\d{10}", message = "Contact number must be a 10-digit number")
    private String contactNumber;
    @Pattern(regexp = "^(https?://)[\\w.-]+\\.[a-zA-Z]{2,}(/.*)?$", message = "Website URL must be a valid URL")
    private String websiteUrl;
    @NotNull(message = "Business type is required")
    private BusinessType businessType;
    @Pattern(regexp = "\\d{2}[A-Z]{5}\\d{4}[A-Z]{1}[1-9A-Z]{1}Z[0-9A-Z]{1}", message = "Invalid GST number")
    private String gstNumber;
    @Pattern(regexp = "[A-Z]{5}\\d{4}[A-Z]", message = "Invalid PAN number")
    private String panNumber;
    @Pattern(regexp = "\\d{9,18}", message = "Invalid bank account number")
    private String settlementBankAccountNumber;
    @Pattern(regexp = "[A-Z]{4}0[A-Z0-9]{6}", message = "Invalid IFSC code")
    private String settlementBankIfscCode;
    @Size(max = 100, message = "Account holder name must be at most 100 characters")
    private String settlementBankAccountHolderName;
}
