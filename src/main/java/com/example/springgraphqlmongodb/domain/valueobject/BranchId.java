package com.example.springgraphqlmongodb.domain.valueobject;

import lombok.Value;

/**
 * Value Object for Branch ID - DDD pattern
 * Immutable and self-validating
 */
@Value
public class BranchId {
    String value;
    
    public BranchId(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Branch ID cannot be null or empty");
        }
        if (value.length() > 50) {
            throw new IllegalArgumentException("Branch ID cannot exceed 50 characters");
        }
        this.value = value.trim();
    }
    
    @Override
    public String toString() {
        return value;
    }
}
