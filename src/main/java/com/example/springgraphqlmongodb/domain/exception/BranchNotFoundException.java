package com.example.springgraphqlmongodb.domain.exception;

/**
 * Domain exception for when branch is not found
 */
public class BranchNotFoundException extends RuntimeException {
    
    public BranchNotFoundException(String message) {
        super(message);
    }
    
    public BranchNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
