package com.wasac.billing.dto.auth;

import com.wasac.billing.domain.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

/** Signup payload. Roles are optional; defaults to ROLE_CUSTOMER. */
public record SignupRequest(
        @NotBlank String fullName,
        @NotBlank @Email String email,
        @Pattern(regexp = "^\\+[1-9]\\d{0,3}$", message = "Country code must start with + and contain 1 to 4 digits")
        String countryCode,
        @NotBlank @Pattern(regexp = "^\\d{9}$", message = "Phone number must contain 9 digits, for example 788123456")
        String phoneNumber,
        @NotBlank
        @Size(min = 8, message = "Password must be at least 8 characters")
        @Pattern(
                regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).+$",
                message = "Password must contain uppercase, lowercase, number, and symbol")
        String password,
        Set<Role> roles,
        Long customerId
) {
}
