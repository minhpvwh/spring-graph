package com.example.springgraphqlmongodb.model.dto;

import lombok.Data;

/**
 * Sort input DTO
 */
@Data
public class SortInput {
    private String field = "name";
    private SortDirection direction = SortDirection.ASC;
    
    public enum SortDirection {
        ASC, DESC
    }
    
    /**
     * Validate sort field
     */
    public void validate() {
        // Allowed sort fields
        String[] allowedFields = {"name", "region", "manager", "address", "phone"};
        
        if (field == null || field.trim().isEmpty()) {
            field = "name";
        } else {
            boolean isValid = false;
            for (String allowedField : allowedFields) {
                if (allowedField.equals(field)) {
                    isValid = true;
                    break;
                }
            }
            if (!isValid) {
                field = "name"; // Default to name if invalid field
            }
        }
    }
}
