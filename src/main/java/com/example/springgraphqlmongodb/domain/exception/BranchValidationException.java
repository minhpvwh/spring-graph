package com.example.springgraphqlmongodb.domain.exception;

/**
 * Domain exception for branch validation errors
 */
public class BranchValidationException extends RuntimeException {
    
    private final String field;
    private final Object value;
    
    public BranchValidationException(String message) {
        super(message);
        this.field = null;
        this.value = null;
    }
    
    public BranchValidationException(String message, String field, Object value) {
        super(message);
        this.field = field;
        this.value = value;
    }
    
    public BranchValidationException(String message, Throwable cause) {
        super(message, cause);
        this.field = null;
        this.value = null;
    }
    
    public String getField() {
        return field;
    }
    
    public Object getValue() {
        return value;
    }
}
