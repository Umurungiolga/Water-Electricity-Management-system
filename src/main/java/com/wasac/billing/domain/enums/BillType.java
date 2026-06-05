package com.wasac.billing.domain.enums;

/**
 * Billing model. Water is POSTPAID; electricity is being migrated from
 * PREPAID to POSTPAID, so both are supported.
 */
public enum BillType {
    POSTPAID,
    PREPAID
}
