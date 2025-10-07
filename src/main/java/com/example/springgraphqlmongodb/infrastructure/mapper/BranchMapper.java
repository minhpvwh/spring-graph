package com.example.springgraphqlmongodb.infrastructure.mapper;

import com.example.springgraphqlmongodb.domain.aggregate.BranchAggregate;
import com.example.springgraphqlmongodb.domain.valueobject.BranchId;
import com.example.springgraphqlmongodb.model.Branch;
import com.example.springgraphqlmongodb.model.dto.BranchFilter;
import com.example.springgraphqlmongodb.model.dto.BranchSearchResult;
import com.example.springgraphqlmongodb.model.dto.PaginationInput;
import com.example.springgraphqlmongodb.model.dto.SortInput;
import com.example.springgraphqlmongodb.domain.specification.BranchSpecification;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/**
 * MapStruct mapper for converting between DTOs and domain objects
 */
@Mapper
public interface BranchMapper {
    
    BranchMapper INSTANCE = Mappers.getMapper(BranchMapper.class);
    
    /**
     * Convert domain aggregate to MongoDB entity
     */
    @Mapping(target = "id", source = "id.value")
    Branch toEntity(BranchAggregate aggregate);
    
    /**
     * Convert MongoDB entity to domain aggregate
     */
    @Mapping(target = "id", expression = "java(new BranchId(entity.getId()))")
    BranchAggregate toAggregate(Branch entity);
    
    /**
     * Convert filter DTO to domain specification
     */
    BranchSpecification toSpecification(BranchFilter filter);
    
    /**
     * Convert pagination DTO to Spring Pageable
     */
    default Pageable toPageable(PaginationInput pagination, SortInput sort) {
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
    default BranchSearchResult toSearchResult(Page<BranchAggregate> page) {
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
