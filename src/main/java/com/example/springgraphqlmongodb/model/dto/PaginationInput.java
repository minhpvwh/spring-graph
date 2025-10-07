package com.example.springgraphqlmongodb.model.dto;

import lombok.Data;

/**
 * Pagination input DTO
 */
@Data
public class PaginationInput {
    private int page = 1;
    private int size = 10;
    private int maxSize = 100;
    
    /**
     * Validate and normalize pagination parameters
     */
    public void validate() {
        if (page < 1) {
            page = 1;
        }
        if (size < 1) {
            size = 10;
        }
        if (size > maxSize) {
            size = maxSize;
        }
    }
}
