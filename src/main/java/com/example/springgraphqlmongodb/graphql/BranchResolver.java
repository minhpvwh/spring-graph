package com.example.springgraphqlmongodb.graphql;

import com.example.springgraphqlmongodb.application.query.BranchQueryService;
import com.example.springgraphqlmongodb.domain.aggregate.BranchAggregate;
import com.example.springgraphqlmongodb.domain.valueobject.BranchId;
import com.example.springgraphqlmongodb.infrastructure.mapper.BranchMapper;
import com.example.springgraphqlmongodb.model.Branch;
import com.example.springgraphqlmongodb.model.dto.*;
import graphql.schema.DataFetchingEnvironment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

/**
 * GraphQL resolver for Branch operations
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class BranchResolver {

    private final BranchQueryService branchQueryService;
    private final BranchMapper branchMapper;

    /**
     * GraphQL query to get branch information by ID
     * Only fetches the fields requested by the client (dynamic projection)
     *
     * @param id Branch ID
     * @param environment DataFetchingEnvironment to extract requested fields
     * @return Branch with only the requested fields populated
     */
    @QueryMapping
    public Branch branchInfo(@Argument String id, DataFetchingEnvironment environment) {
        log.info("Processing branchInfo query for ID: {}", id);
        
        BranchId branchId = new BranchId(id);
        BranchAggregate aggregate = branchQueryService.findById(branchId, environment);
        
        return branchMapper.toEntity(aggregate);
    }

    /**
     * GraphQL query to search branches with multiple conditions
     * Only fetches the fields requested by the client (dynamic projection)
     *
     * @param filter Filter conditions
     * @param pagination Pagination parameters
     * @param sort Sort parameters
     * @param environment DataFetchingEnvironment to extract requested fields
     * @return BranchSearchResult with pagination info
     */
    @QueryMapping
    public BranchSearchResult searchBranches(
            @Argument BranchFilter filter,
            @Argument PaginationInput pagination,
            @Argument SortInput sort,
            DataFetchingEnvironment environment) {
        
        log.info("Processing searchBranches query with filter: {}", filter);
        
        // Set default values if not provided
        if (pagination == null) {
            pagination = new PaginationInput();
        }
        if (sort == null) {
            sort = new SortInput();
        }
        
        // Convert DTOs to domain objects
        BranchSpecification specification = branchMapper.toSpecification(filter);
        Pageable pageable = branchMapper.toPageable(pagination, sort);
        
        // Search using domain service
        Page<BranchAggregate> page = branchQueryService.searchBranches(specification, pageable, environment);
        
        // Convert back to DTO
        return branchMapper.toSearchResult(page);
    }
}
