package com.payflo.payflo.merchant.dto.request;

import com.payflo.payflo.common.enums.Environment;
import jakarta.validation.constraints.NotNull;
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
public class CreateApiKeyRequest {
    @NotNull(message = "Environment is required")
    private Environment environment;
}
