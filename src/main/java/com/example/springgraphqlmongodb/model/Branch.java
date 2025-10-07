package com.example.springgraphqlmongodb.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 * Branch entity model for MongoDB
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "branch")
public class Branch {
    
    @Id
    private String id;
    
    @Field("name")
    private String name;
    
    @Field("address")
    private String address;
    
    @Field("phone")
    private String phone;
    
    @Field("manager")
    private String manager;
    
    @Field("region")
    private String region;
}
