package com.example.springgraphqlmongodb.infrastructure.repository;

import com.example.springgraphqlmongodb.domain.aggregate.BranchAggregate;
import com.example.springgraphqlmongodb.domain.specification.BranchSpecification;
import com.example.springgraphqlmongodb.domain.valueobject.BranchId;
import graphql.schema.DataFetchingEnvironment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

/**
 * Repository interface for Branch query operations
 */
public interface BranchQueryRepository {

    /**
     * Find branch by ID with dynamic projection
     */
    Optional<BranchAggregate> findByIdWithProjection(BranchId id, DataFetchingEnvironment environment);

    /**
     * Find branches by specification with pagination
     */
    Page<BranchAggregate> findBySpecification(BranchSpecification specification, Pageable pageable, DataFetchingEnvironment environment);

    /**
     * Count branches matching specification
     */
    long countBySpecification(BranchSpecification specification);

    /**
     * Check if branch exists by ID
     */
    boolean existsById(BranchId id);
}
