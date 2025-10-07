package com.example.springgraphqlmongodb.infrastructure.query;

import com.example.springgraphqlmongodb.domain.valueobject.BranchId;
import graphql.schema.DataFetchingEnvironment;
import lombok.Builder;
import lombok.Data;
import org.bson.Document;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.query.Query;

/**
 * Builder Pattern for constructing complex MongoDB queries
 */
@Data
@Builder
public class BranchQueryBuilder {
    
    private BranchId id;
    private BranchSpecification specification;
    private Pageable pageable;
    private DataFetchingEnvironment environment;
    private Document projection;
    
    /**
     * Build query for finding by ID
     */
    public Query buildFindByIdQuery() {
        if (id == null) {
            throw new IllegalArgumentException("Branch ID is required");
        }
        
        Query query = new Query();
        query.addCriteria(org.springframework.data.mongodb.core.query.Criteria.where("_id").is(id.getValue()));
        
        if (projection != null) {
            query.fields().putAll(projection);
        }
        
        return query;
    }
    
    /**
     * Build query for searching with specification
     */
    public Query buildSearchQuery() {
        Query query = new Query();
        
        if (specification != null) {
            query.addCriteria(specification.toCriteria());
        }
        
        if (pageable != null) {
            query.with(pageable);
        }
        
        if (projection != null) {
            query.fields().putAll(projection);
        }
        
        return query;
    }
    
    /**
     * Build count query
     */
    public Query buildCountQuery() {
        Query query = new Query();
        
        if (specification != null) {
            query.addCriteria(specification.toCriteria());
        }
        
        return query;
    }
    
    /**
     * Extract projection from GraphQL environment
     */
    public static Document extractProjection(DataFetchingEnvironment environment) {
        if (environment == null) {
            return new Document();
        }
        
        // Use existing GraphQLFieldExtractor utility
        Set<String> requestedFields = com.example.springgraphqlmongodb.util.GraphQLFieldExtractor
                .extractFieldNames(environment);
        return com.example.springgraphqlmongodb.util.GraphQLFieldExtractor
                .buildProjectionDocument(requestedFields);
    }
    
    /**
     * Create pageable from pagination parameters
     */
    public static Pageable createPageable(int page, int size, String sortField, Sort.Direction direction) {
        Sort sort = Sort.by(direction, sortField);
        return PageRequest.of(page, size, sort);
    }
    
    /**
     * Fluent API for building queries
     */
    public static BranchQueryBuilderBuilder builder() {
        return new BranchQueryBuilderBuilder();
    }
    
    /**
     * Builder with ID
     */
    public BranchQueryBuilder withId(BranchId id) {
        this.id = id;
        return this;
    }
    
    /**
     * Builder with specification
     */
    public BranchQueryBuilder withSpecification(BranchSpecification specification) {
        this.specification = specification;
        return this;
    }
    
    /**
     * Builder with pagination
     */
    public BranchQueryBuilder withPagination(int page, int size) {
        this.pageable = PageRequest.of(page, size);
        return this;
    }
    
    /**
     * Builder with sorting
     */
    public BranchQueryBuilder withSorting(String field, Sort.Direction direction) {
        Sort sort = Sort.by(direction, field);
        if (this.pageable == null) {
            this.pageable = PageRequest.of(0, 10, sort);
        } else {
            this.pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
        }
        return this;
    }
    
    /**
     * Builder with GraphQL environment
     */
    public BranchQueryBuilder withGraphQLEnvironment(DataFetchingEnvironment environment) {
        this.environment = environment;
        this.projection = extractProjection(environment);
        return this;
    }
}
