package com.reconiq.domain.valueobject;

import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.util.UUID;

/**
 * Idempotency Key Value Object
 * Ensures operations can be safely retried without side effects
 * REQUIRED for financial transactions
 */
@Getter
@EqualsAndHashCode
public final class IdempotencyKey {
    private final String value;

    private IdempotencyKey(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Idempotency key cannot be null or empty");
        }
        if (value.length() > 255) {
            throw new IllegalArgumentException("Idempotency key too long (max 255 characters)");
        }
        this.value = value;
    }

    public static IdempotencyKey of(String value) {
        return new IdempotencyKey(value);
    }

    public static IdempotencyKey generate() {
        return new IdempotencyKey(UUID.randomUUID().toString());
    }

    @Override
    public String toString() {
        return value;
    }
}