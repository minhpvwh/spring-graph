package com.example.springgraphqlmongodb.util;

import graphql.execution.DataFetcherResult;
import graphql.language.Field;
import graphql.language.SelectionSet;
import graphql.schema.DataFetchingEnvironment;
import lombok.extern.slf4j.Slf4j;
import org.bson.Document;
import org.springframework.data.mongodb.core.query.BasicQuery;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Utility class to extract requested fields from GraphQL query and build MongoDB projection
 */
@Slf4j
public class GraphQLFieldExtractor {

    /**
     * Extract field names from GraphQL selection set
     *
     * @param environment DataFetchingEnvironment from GraphQL resolver
     * @return Set of field names requested by the client
     */
    public static Set<String> extractFieldNames(DataFetchingEnvironment environment) {
        Set<String> fieldNames = new HashSet<>();
        
        try {
            // Get the selection set from the environment
            SelectionSet selectionSet = environment.getSelectionSet();
            
            if (selectionSet != null) {
                // Extract field names from selections
                for (graphql.language.Selection selection : selectionSet.getSelections()) {
                    if (selection instanceof Field) {
                        Field field = (Field) selection;
                        fieldNames.add(field.getName());
                        
                        // Recursively extract nested field names if any
                        if (field.getSelectionSet() != null) {
                            extractNestedFields(field.getSelectionSet(), fieldNames, "");
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.warn("Error extracting field names from GraphQL selection set: {}", e.getMessage());
            // If extraction fails, return all possible fields as fallback
            fieldNames.addAll(getAllBranchFields());
        }
        
        log.debug("Extracted field names: {}", fieldNames);
        return fieldNames;
    }

    /**
     * Recursively extract nested field names
     *
     * @param selectionSet GraphQL selection set
     * @param fieldNames Set to collect field names
     * @param prefix Current field prefix
     */
    private static void extractNestedFields(SelectionSet selectionSet, Set<String> fieldNames, String prefix) {
        for (graphql.language.Selection selection : selectionSet.getSelections()) {
            if (selection instanceof Field) {
                Field field = (Field) selection;
                String fullFieldName = prefix.isEmpty() ? field.getName() : prefix + "." + field.getName();
                fieldNames.add(fullFieldName);
                
                if (field.getSelectionSet() != null) {
                    extractNestedFields(field.getSelectionSet(), fieldNames, fullFieldName);
                }
            }
        }
    }

    /**
     * Build MongoDB projection document from field names
     *
     * @param fieldNames Set of field names to include in projection
     * @return MongoDB Document for projection
     */
    public static Document buildProjectionDocument(Set<String> fieldNames) {
        Document projection = new Document();
        
        // Always include _id field
        projection.append("_id", 1);
        
        // Add requested fields
        for (String fieldName : fieldNames) {
            projection.append(fieldName, 1);
        }
        
        log.debug("Built projection document: {}", projection);
        return projection;
    }

    /**
     * Build BasicQuery with projection for MongoDB
     *
     * @param queryFilter Query filter document
     * @param projection Projection document
     * @return BasicQuery with projection
     */
    public static BasicQuery buildQueryWithProjection(Document queryFilter, Document projection) {
        BasicQuery query = new BasicQuery(queryFilter.toJson());
        query.fields().putAll(projection);
        
        log.debug("Built query with projection - Filter: {}, Projection: {}", queryFilter, projection);
        return query;
    }

    /**
     * Get all possible fields for Branch entity
     *
     * @return List of all Branch field names
     */
    private static List<String> getAllBranchFields() {
        List<String> fields = new ArrayList<>();
        fields.add("id");
        fields.add("name");
        fields.add("address");
        fields.add("phone");
        fields.add("manager");
        fields.add("region");
        return fields;
    }
}
