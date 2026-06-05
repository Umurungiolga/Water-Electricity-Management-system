package com.wasac.billing.dto.meter;

import com.wasac.billing.domain.Meter;
import com.wasac.billing.domain.enums.MeterType;
import com.wasac.billing.domain.enums.Status;

import java.time.LocalDate;

public record MeterResponse(
        Long id,
        String meterNumber,
        MeterType meterType,
        LocalDate installationDate,
        Status status,
        Long customerId,
        String customerName
) {
    public static MeterResponse from(Meter m) {
        return new MeterResponse(
                m.getId(), m.getMeterNumber(), m.getMeterType(),
                m.getInstallationDate(), m.getStatus(),
                m.getCustomer().getId(), m.getCustomer().getFullName());
    }
}
