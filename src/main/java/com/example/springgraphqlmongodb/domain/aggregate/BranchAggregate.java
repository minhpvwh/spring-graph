package com.example.springgraphqlmongodb.domain.aggregate;

import com.example.springgraphqlmongodb.domain.valueobject.BranchId;
import lombok.Builder;
import lombok.Data;

/**
 * Branch Aggregate Root - DDD pattern
 * Represents the main business entity with business rules
 */
@Data
@Builder
public class BranchAggregate {
    
    private BranchId id;
    private String name;
    private String address;
    private String phone;
    private String manager;
    private String region;
    
    /**
     * Business rule: Branch name cannot be empty
     */
    public void validateName() {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Branch name cannot be empty");
        }
    }
    
    /**
     * Business rule: Manager name cannot be empty
     */
    public void validateManager() {
        if (manager == null || manager.trim().isEmpty()) {
            throw new IllegalArgumentException("Manager name cannot be empty");
        }
    }
    
    /**
     * Business rule: Phone format validation
     */
    public void validatePhone() {
        if (phone != null && !phone.matches("^[0-9\\-\\+\\s\\(\\)]+$")) {
            throw new IllegalArgumentException("Invalid phone format");
        }
    }
    
    /**
     * Validate all business rules
     */
    public void validate() {
        validateName();
        validateManager();
        validatePhone();
    }
    
}
