package com.example.springgraphqlmongodb.model.dto;

import lombok.Data;

/**
 * Filter DTO for branch search
 */
@Data
public class BranchFilter {
    private String name;
    private String region;
    private String manager;
    private String address;
    private String phone;
    private String nameContains;
    private String addressContains;
    private String managerContains;
}
