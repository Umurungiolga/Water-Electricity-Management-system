package com.wasac.billing.dto.bill;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * Generate a postpaid bill from a captured meter reading.
 * {@code dueDate} is optional (defaults to 15 days after generation).
 */
public record GenerateBillRequest(
        @NotNull Long readingId,
        LocalDate dueDate
) {
}
