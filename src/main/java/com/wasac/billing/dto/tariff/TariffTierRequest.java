package com.wasac.billing.dto.tariff;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

/** A consumption band. {@code toUnit} null means "and above". */
public record TariffTierRequest(
        @NotNull @PositiveOrZero BigDecimal fromUnit,
        BigDecimal toUnit,
        @NotNull @PositiveOrZero BigDecimal ratePerUnit
) {
}
