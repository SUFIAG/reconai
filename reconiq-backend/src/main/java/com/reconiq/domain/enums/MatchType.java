package com.reconiq.domain.enums;

/**
 * Match type enumeration
 * Represents the strategy used to match transactions
 */
public enum MatchType {
    EXACT,              // Exact match (amount + date + reference)
    FEE_TOLERANCE,      // Amount match with fee tolerance
    DATE_TOLERANCE,     // Exact amount, date within tolerance
    FUZZY,              // Combined tolerances (date + amount)
    MANUAL,             // Manually matched by user
    NO_MATCH            // No match found
}