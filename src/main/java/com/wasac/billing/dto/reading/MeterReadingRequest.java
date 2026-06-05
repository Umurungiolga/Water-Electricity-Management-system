package com.wasac.billing.dto.reading;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Capture a reading. {@code previousReading} is optional: when omitted, the
 * system uses the meter's last recorded current reading (or 0 for a new meter).
 */
public record MeterReadingRequest(
        @NotNull Long meterId,
        @PositiveOrZero BigDecimal previousReading,
        @NotNull @PositiveOrZero BigDecimal currentReading,
        LocalDate readingDate
) {
}
