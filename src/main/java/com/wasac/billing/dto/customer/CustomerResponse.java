package com.wasac.billing.dto.customer;

import com.wasac.billing.domain.Customer;
import com.wasac.billing.domain.enums.Status;

public record CustomerResponse(
        Long id,
        String fullName,
        String nationalId,
        String email,
        String phoneNumber,
        String address,
        Status status,
        int meterCount
) {
    public static CustomerResponse from(Customer c) {
        return new CustomerResponse(
                c.getId(), c.getFullName(), c.getNationalId(), c.getEmail(),
                c.getPhoneNumber(), c.getAddress(), c.getStatus(),
                c.getMeters() == null ? 0 : c.getMeters().size());
    }
}
