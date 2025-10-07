package com.example.springgraphqlmongodb.infrastructure.repository;

import com.example.springgraphqlmongodb.domain.aggregate.BranchAggregate;
import com.example.springgraphqlmongodb.domain.specification.BranchSpecification;
import com.example.springgraphqlmongodb.domain.valueobject.BranchId;
import com.example.springgraphqlmongodb.infrastructure.mapper.BranchMapper;
import com.example.springgraphqlmongodb.infrastructure.query.BranchQueryBuilder;
import com.example.springgraphqlmongodb.model.Branch;
import graphql.schema.DataFetchingEnvironment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * MongoDB implementation of BranchQueryRepository
 */
@Repository
@RequiredArgsConstructor
@Slf4j
public class MongoBranchQueryRepository implements BranchQueryRepository {

    private final MongoTemplate mongoTemplate;
    private final BranchMapper branchMapper;
    private static final String COLLECTION_NAME = "branch";

    @Override
    public Optional<BranchAggregate> findByIdWithProjection(BranchId id, DataFetchingEnvironment environment) {
        try {
            log.debug("Finding branch with ID: {} and projection", id);

            Query query = BranchQueryBuilder.builder()
                    .withId(id)
                    .withGraphQLEnvironment(environment)
                    .buildFindByIdQuery();

            Branch entity = mongoTemplate.findOne(query, Branch.class, COLLECTION_NAME);
            
            return Optional.ofNullable(entity)
                    .map(branchMapper::toAggregate);

        } catch (Exception e) {
            log.error("Error finding branch with ID: {}", id, e);
            return Optional.empty();
        }
    }

    @Override
    public Page<BranchAggregate> findBySpecification(BranchSpecification specification, Pageable pageable, DataFetchingEnvironment environment) {
        try {
            log.debug("Searching branches with specification: {}", specification);

            Query query = BranchQueryBuilder.builder()
                    .withSpecification(specification)
                    .withPagination(pageable.getPageNumber(), pageable.getPageSize())
                    .withSorting(pageable.getSort().toString().split(":")[0], 
                               pageable.getSort().isAscending() ? 
                               org.springframework.data.domain.Sort.Direction.ASC : 
                               org.springframework.data.domain.Sort.Direction.DESC)
                    .withGraphQLEnvironment(environment)
                    .buildSearchQuery();

            List<Branch> entities = mongoTemplate.find(query, Branch.class, COLLECTION_NAME);
            List<BranchAggregate> aggregates = entities.stream()
                    .map(branchMapper::toAggregate)
                    .collect(Collectors.toList());

            long totalCount = countBySpecification(specification);

            return new PageImpl<>(aggregates, pageable, totalCount);

        } catch (Exception e) {
            log.error("Error searching branches", e);
            throw new RuntimeException("Failed to search branches", e);
        }
    }

    @Override
    public long countBySpecification(BranchSpecification specification) {
        try {
            Query query = BranchQueryBuilder.builder()
                    .withSpecification(specification)
                    .buildCountQuery();

            return mongoTemplate.count(query, COLLECTION_NAME);

        } catch (Exception e) {
            log.error("Error counting branches", e);
            throw new RuntimeException("Failed to count branches", e);
        }
    }

    @Override
    public boolean existsById(BranchId id) {
        try {
            Query query = BranchQueryBuilder.builder()
                    .withId(id)
                    .buildFindByIdQuery();

            return mongoTemplate.exists(query, COLLECTION_NAME);

        } catch (Exception e) {
            log.error("Error checking if branch exists with ID: {}", id, e);
            return false;
        }
    }
}
