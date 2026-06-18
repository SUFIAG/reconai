package com.reconiq.domain.valueobject;

import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.util.UUID;

@Getter
@EqualsAndHashCode
public class ReconciliationJobId {
    private final String value;

    private ReconciliationJobId(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("ReconciliationJobId cannot be null or empty");
        }
        this.value = value;
    }

    public static ReconciliationJobId of(String value) {
        return new ReconciliationJobId(value);
    }

    public static ReconciliationJobId generate() {
        return new ReconciliationJobId(UUID.randomUUID().toString());
    }

    @Override
    public String toString() {
        return value;
    }
}
