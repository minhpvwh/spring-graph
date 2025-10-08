package com.example.springgraphqlmongodb.infrastructure.mapper;

import com.example.springgraphqlmongodb.domain.aggregate.BranchAggregate;
import com.example.springgraphqlmongodb.domain.valueobject.BranchId;
import com.example.springgraphqlmongodb.model.Branch;
import com.example.springgraphqlmongodb.model.dto.BranchFilter;
import com.example.springgraphqlmongodb.model.dto.BranchSearchResult;
import com.example.springgraphqlmongodb.model.dto.PaginationInput;
import com.example.springgraphqlmongodb.model.dto.SortInput;
import com.example.springgraphqlmongodb.domain.specification.BranchSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

/**
 * Regular mapper for converting between DTOs and domain objects
 */
@Component
public class BranchMapper {
    
    /**
     * Convert domain aggregate to MongoDB entity
     */
    public Branch toEntity(BranchAggregate aggregate) {
        if (aggregate == null) {
            return null;
        }
        
        Branch entity = new Branch();
        entity.setId(aggregate.getId().getValue());
        entity.setName(aggregate.getName());
        entity.setAddress(aggregate.getAddress());
        entity.setPhone(aggregate.getPhone());
        entity.setManager(aggregate.getManager());
        entity.setRegion(aggregate.getRegion());
        
        return entity;
    }
    
    /**
     * Convert MongoDB entity to domain aggregate
     */
    public BranchAggregate toAggregate(Branch entity) {
        if (entity == null) {
            return null;
        }
        
        return BranchAggregate.builder()
                .id(new BranchId(entity.getId()))
                .name(entity.getName())
                .address(entity.getAddress())
                .phone(entity.getPhone())
                .manager(entity.getManager())
                .region(entity.getRegion())
                .build();
    }
    
    /**
     * Convert filter DTO to domain specification
     */
    public BranchSpecification toSpecification(BranchFilter filter) {
        if (filter == null) {
            return new BranchSpecification();
        }
        
        return BranchSpecification.builder()
                .name(filter.getName())
                .region(filter.getRegion())
                .manager(filter.getManager())
                .address(filter.getAddress())
                .phone(filter.getPhone())
                .nameContains(filter.getNameContains())
                .addressContains(filter.getAddressContains())
                .managerContains(filter.getManagerContains())
                .build();
    }
    
    /**
     * Convert pagination DTO to Spring Pageable
     */
    public Pageable toPageable(PaginationInput pagination, SortInput sort) {
        if (pagination == null) {
            pagination = new PaginationInput();
        }
        if (sort == null) {
            sort = new SortInput();
        }
        
        Sort.Direction direction = sort.getDirection() == SortInput.SortDirection.DESC 
            ? Sort.Direction.DESC : Sort.Direction.ASC;
        
        return PageRequest.of(
            pagination.getPage() - 1, // Convert to 0-based
            pagination.getSize(),
            Sort.by(direction, sort.getField())
        );
    }
    
    /**
     * Convert Spring Page to search result DTO
     */
    public BranchSearchResult toSearchResult(Page<BranchAggregate> page) {
        if (page == null) {
            return new BranchSearchResult();
        }
        
        BranchSearchResult result = new BranchSearchResult();
        result.setBranches(page.getContent().stream()
            .map(this::toEntity)
            .toList());
        result.setTotalCount((int) page.getTotalElements());
        result.setPage(page.getNumber() + 1); // Convert to 1-based
        result.setSize(page.getSize());
        result.setTotalPages(page.getTotalPages());
        result.setHasNext(page.hasNext());
        result.setHasPrevious(page.hasPrevious());
        return result;
    }
    
}
