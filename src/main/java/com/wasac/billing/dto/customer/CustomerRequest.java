package com.wasac.billing.dto.customer;

import com.wasac.billing.domain.enums.Status;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CustomerRequest(
        @NotBlank String fullName,
        @NotBlank String nationalId,
        @NotBlank @Email String email,
        @NotBlank String phoneNumber,
        @NotBlank String address,
        Status status
) {
}
