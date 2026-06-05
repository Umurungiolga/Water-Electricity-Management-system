package com.wasac.billing.domain;

import jakarta.persistence.*;
import lombok.*;

/**
 * Customer notification. Rows are inserted by database triggers/stored
 * procedures (see DatabaseRoutineInitializer) when a bill is generated or
 * fully paid, and can also be created from application code.
 */
@Entity
@Table(name = "notifications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "bill_id")
    private Long billId;

    @Column(nullable = false, length = 500)
    private String message;

    @Column(name = "notification_type", length = 30)
    private String notificationType;

    @Column(name = "is_read", nullable = false)
    @Builder.Default
    private boolean read = false;

    @Column(name = "created_at", nullable = false)
    private java.time.Instant createdAt;

    @PrePersist
    void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = java.time.Instant.now();
        }
    }
}
