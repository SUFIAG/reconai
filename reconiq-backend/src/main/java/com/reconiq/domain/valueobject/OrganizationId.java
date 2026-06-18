package com.reconiq.domain.valueobject;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.util.UUID;

/**
 * Organization ID value object
 */
@Getter
@ToString
@EqualsAndHashCode
public class OrganizationId {
    private final String value;

    private OrganizationId(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("OrganizationId cannot be null or empty");
        }
        this.value = value;
    }

    public static OrganizationId of(String value) {
        return new OrganizationId(value);
    }

    public static OrganizationId generate() {
        return new OrganizationId(UUID.randomUUID().toString());
    }
}

