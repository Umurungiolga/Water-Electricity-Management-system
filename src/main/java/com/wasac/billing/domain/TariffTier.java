package com.wasac.billing.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * A single consumption band for a TIERED tariff, e.g. 0-10 units at rate A,
 * 11-50 units at rate B, etc. {@code toUnit} = null means "and above".
 */
@Entity
@Table(name = "tariff_tiers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TariffTier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tariff_id", nullable = false)
    private Tariff tariff;

    @Column(name = "from_unit", nullable = false, precision = 14, scale = 2)
    private BigDecimal fromUnit;

    /** Upper bound (inclusive). Null means unbounded (highest tier). */
    @Column(name = "to_unit", precision = 14, scale = 2)
    private BigDecimal toUnit;

    @Column(nullable = false, precision = 14, scale = 4)
    private BigDecimal ratePerUnit;
}
