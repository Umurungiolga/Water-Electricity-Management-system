package com.wasac.billing.domain.enums;

/**
 * System roles. Stored with the ROLE_ prefix so they map directly to
 * Spring Security authorities.
 */
public enum Role {
    ROLE_ADMIN,
    ROLE_OPERATOR,
    ROLE_FINANCE,
    ROLE_CUSTOMER
}
