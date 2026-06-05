package com.wasac.billing.dto.reading;

import com.wasac.billing.domain.MeterReading;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MeterReadingResponse(
        Long id,
        Long meterId,
        String meterNumber,
        BigDecimal previousReading,
        BigDecimal currentReading,
        BigDecimal consumption,
        LocalDate readingDate,
        int billingMonth,
        int billingYear,
        boolean billed
) {
    public static MeterReadingResponse from(MeterReading r) {
        return new MeterReadingResponse(
                r.getId(), r.getMeter().getId(), r.getMeter().getMeterNumber(),
                r.getPreviousReading(), r.getCurrentReading(), r.getConsumption(),
                r.getReadingDate(), r.getBillingMonth(), r.getBillingYear(), r.isBilled());
    }
}
