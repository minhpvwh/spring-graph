package com.example.springgraphqlmongodb.model.dto;

import com.example.springgraphqlmongodb.model.Branch;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Search result DTO for branch search
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BranchSearchResult {
    private List<Branch> branches;
    private int totalCount;
    private int page;
    private int size;
    private int totalPages;
    private boolean hasNext;
    private boolean hasPrevious;
    
    /**
     * Calculate derived fields
     */
    public void calculateDerivedFields() {
        if (size > 0) {
            totalPages = (int) Math.ceil((double) totalCount / size);
        } else {
            totalPages = 0;
        }
        
        hasNext = page < totalPages;
        hasPrevious = page > 1;
    }
}
