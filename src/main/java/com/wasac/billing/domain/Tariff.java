package com.wasac.billing.domain;

import com.wasac.billing.domain.enums.MeterType;
import com.wasac.billing.domain.enums.TariffType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Versioned tariff configuration. Each (meterType, version) is unique and a
 * new version supersedes the previous one from its effectiveFrom date.
 * New tariffs only apply to future billing cycles.
 */
@Entity
@Table(name = "tariffs", uniqueConstraints = {
        @UniqueConstraint(name = "uk_tariff_type_version", columnNames = {"meter_type", "version"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Tariff {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "meter_type", nullable = false, length = 20)
    private MeterType meterType;

    @Column(nullable = false)
    private int version;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TariffType tariffType;

    /** Rate per consumption unit used for FLAT tariffs (FRW / unit). */
    @Column(precision = 14, scale = 4)
    private BigDecimal flatRatePerUnit;

    /** Fixed monthly service charge (FRW). */
    @Column(nullable = false, precision = 14, scale = 2)
    @Builder.Default
    private BigDecimal serviceCharge = BigDecimal.ZERO;

    /** VAT / tax percentage applied to charges (e.g. 18.00 for 18%). */
    @Column(nullable = false, precision = 6, scale = 2)
    @Builder.Default
    private BigDecimal vatPercentage = BigDecimal.ZERO;

    /** Late payment penalty percentage applied to overdue balance. */
    @Column(nullable = false, precision = 6, scale = 2)
    @Builder.Default
    private BigDecimal penaltyPercentage = BigDecimal.ZERO;

    /** Date from which this tariff version is effective. */
    @Column(nullable = false)
    private LocalDate effectiveFrom;

    /** Only one active tariff per meter type at any time. */
    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;

    @OneToMany(mappedBy = "tariff", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("fromUnit ASC")
    @Builder.Default
    private List<TariffTier> tiers = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }
}
