package com.wasac.billing.dto.tariff;

import com.wasac.billing.domain.enums.MeterType;
import com.wasac.billing.domain.enums.TariffType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record TariffRequest(
        @NotNull MeterType meterType,
        @NotNull TariffType tariffType,
        BigDecimal flatRatePerUnit,
        @PositiveOrZero BigDecimal serviceCharge,
        @PositiveOrZero BigDecimal vatPercentage,
        @PositiveOrZero BigDecimal penaltyPercentage,
        LocalDate effectiveFrom,
        @Valid List<TariffTierRequest> tiers
) {
}
