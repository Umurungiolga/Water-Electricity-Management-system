package com.wasac.billing.dto.user;

import com.wasac.billing.domain.User;
import com.wasac.billing.domain.enums.Role;
import com.wasac.billing.domain.enums.Status;

import java.util.Set;
import java.util.stream.Collectors;

public record UserResponse(
        Long id,
        String fullName,
        String email,
        String countryCode,
        String phoneNumber,
        Status status,
        Set<Role> roles,
        Long customerId
) {
    public static UserResponse from(User u) {
        return new UserResponse(
                u.getId(), u.getFullName(), u.getEmail(), u.getCountryCode(), u.getPhoneNumber(),
                u.getStatus(), u.getRoles().stream().collect(Collectors.toSet()),
                u.getCustomer() != null ? u.getCustomer().getId() : null);
    }
}
