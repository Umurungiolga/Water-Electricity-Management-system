package com.wasac.billing.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "meter_readings", uniqueConstraints = {
        // Enforces "only one reading per meter per Month/Year" at DB level.
        @UniqueConstraint(name = "uk_reading_meter_period",
                columnNames = {"meter_id", "billing_year", "billing_month"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MeterReading {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "meter_id", nullable = false)
    private Meter meter;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal previousReading;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal currentReading;

    /** Derived: currentReading - previousReading. */
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal consumption;

    @Column(nullable = false)
    private LocalDate readingDate;

    @Column(name = "billing_month", nullable = false)
    private int billingMonth;

    @Column(name = "billing_year", nullable = false)
    private int billingYear;

    /** Set once a bill has been generated from this reading. */
    @Column(nullable = false)
    @Builder.Default
    private boolean billed = false;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }
}
