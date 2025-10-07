package com.example.springgraphqlmongodb.application.query;

import com.example.springgraphqlmongodb.domain.aggregate.BranchAggregate;
import com.example.springgraphqlmongodb.domain.specification.BranchSpecification;
import com.example.springgraphqlmongodb.domain.valueobject.BranchId;
import com.example.springgraphqlmongodb.infrastructure.repository.BranchQueryRepository;
import graphql.schema.DataFetchingEnvironment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Query Service - CQRS pattern
 * Handles read operations only
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class BranchQueryService {

    private final BranchQueryRepository branchQueryRepository;

    /**
     * Find branch by ID with dynamic projection
     */
    public BranchAggregate findById(BranchId id, DataFetchingEnvironment environment) {
        log.debug("Finding branch by ID: {}", id);
        return branchQueryRepository.findByIdWithProjection(id, environment)
                .orElseThrow(() -> new BranchNotFoundException("Branch not found with ID: " + id));
    }

    /**
     * Search branches with specifications
     */
    public Page<BranchAggregate> searchBranches(
            BranchSpecification specification,
            Pageable pageable,
            DataFetchingEnvironment environment) {
        
        log.debug("Searching branches with specification: {}", specification);
        return branchQueryRepository.findBySpecification(specification, pageable, environment);
    }

    /**
     * Count branches matching specification
     */
    public long countBranches(BranchSpecification specification) {
        return branchQueryRepository.countBySpecification(specification);
    }

    /**
     * Check if branch exists
     */
    public boolean existsById(BranchId id) {
        return branchQueryRepository.existsById(id);
    }
}
