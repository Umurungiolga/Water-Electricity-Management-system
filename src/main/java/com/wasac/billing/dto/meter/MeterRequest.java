package com.wasac.billing.dto.meter;

import com.wasac.billing.domain.enums.MeterType;
import com.wasac.billing.domain.enums.Status;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record MeterRequest(
        @NotBlank String meterNumber,
        @NotNull MeterType meterType,
        @NotNull Long customerId,
        LocalDate installationDate,
        Status status
) {
}
