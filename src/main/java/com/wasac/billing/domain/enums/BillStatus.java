package com.wasac.billing.domain.enums;

public enum BillStatus {
    PENDING,        // generated, awaiting finance/admin approval
    APPROVED,       // approved and payable
    PARTIALLY_PAID, // some payment received, balance remaining
    PAID,           // fully settled
    OVERDUE         // past due date and not fully paid
}
