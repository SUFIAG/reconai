package com.reconiq.domain.valueobject;

import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.util.UUID;

@Getter
@EqualsAndHashCode
public class ExceptionId {
    private final String value;

    private ExceptionId(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("ExceptionId cannot be null or empty");
        }
        this.value = value;
    }

    public static ExceptionId of(String value) {
        return new ExceptionId(value);
    }

    public static ExceptionId generate() {
        return new ExceptionId(UUID.randomUUID().toString());
    }

    @Override
    public String toString() {
        return value;
    }
}