package com.example.springgraphqlmongodb.domain.exception;

/**
 * Base domain exception for all branch-related domain errors
 */
public abstract class BranchDomainException extends RuntimeException {
    
    protected BranchDomainException(String message) {
        super(message);
    }
    
    protected BranchDomainException(String message, Throwable cause) {
        super(message, cause);
    }
    
    /**
     * Get error code for API responses
     */
    public abstract String getErrorCode();
    
    /**
     * Get HTTP status code
     */
    public abstract int getHttpStatusCode();
}
