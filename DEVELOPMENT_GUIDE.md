# 🛠️ Development Guide - Các bước tạo file code trong project

## 📋 **Tổng quan Architecture**

Dự án sử dụng **Clean Architecture** với **Domain-Driven Design (DDD)** patterns:

```
📁 Project Structure
├── 🏗️ Domain Layer (Business Logic)
├── 🔍 Application Layer (Use Cases)
├── 🔧 Infrastructure Layer (Technical Concerns)
├── 🌐 GraphQL Layer (API Interface)
├── 📊 Model Layer (Data Models)
└── 🛠️ Utility Layer (Helpers)
```

---

## 🎯 **Quy trình tạo file code**

### **Bước 1: Xác định Layer và Package**

#### **Domain Layer** (`domain/`)
- **Aggregates**: `domain/aggregate/`
- **Value Objects**: `domain/valueobject/`
- **Specifications**: `domain/specification/`
- **Exceptions**: `domain/exception/`

#### **Application Layer** (`application/`)
- **Query Services**: `application/query/`
- **Command Services**: `application/command/` (nếu cần)

#### **Infrastructure Layer** (`infrastructure/`)
- **Repositories**: `infrastructure/repository/`
- **Mappers**: `infrastructure/mapper/`
- **Query Builders**: `infrastructure/query/`

#### **GraphQL Layer** (`graphql/`)
- **Resolvers**: `graphql/`

#### **Model Layer** (`model/`)
- **Entities**: `model/`
- **DTOs**: `model/dto/`

#### **Utility Layer** (`util/`)
- **Helpers**: `util/`

---

## 🏗️ **Bước 2: Tạo Domain Layer**

### **2.1 Tạo Value Object**

```java
// File: domain/valueobject/NewValueObject.java
package com.example.springgraphqlmongodb.domain.valueobject;

import lombok.Value;

@Value
public class NewValueObject {
    String value;
    
    public NewValueObject(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Value cannot be null or empty");
        }
        this.value = value.trim();
    }
    
    @Override
    public String toString() {
        return value;
    }
}
```

### **2.2 Tạo Aggregate**

```java
// File: domain/aggregate/NewAggregate.java
package com.example.springgraphqlmongodb.domain.aggregate;

import com.example.springgraphqlmongodb.domain.valueobject.NewValueObject;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class NewAggregate {
    
    private NewValueObject id;
    private String name;
    private String description;
    
    /**
     * Business rule validation
     */
    public void validate() {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
    }
}
```

### **2.3 Tạo Specification**

```java
// File: domain/specification/NewSpecification.java
package com.example.springgraphqlmongodb.domain.specification;

import lombok.Builder;
import lombok.Data;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.util.function.Predicate;

@Data
@Builder
public class NewSpecification implements Predicate<NewAggregate> {

    private String name;
    private String nameContains;

    /**
     * Build MongoDB Criteria
     */
    public Criteria toCriteria() {
        Criteria criteria = new Criteria();
        boolean hasCriteria = false;

        if (name != null && !name.trim().isEmpty()) {
            criteria.and("name").is(name);
            hasCriteria = true;
        }

        if (nameContains != null && !nameContains.trim().isEmpty()) {
            criteria.and("name").regex(nameContains, "i");
            hasCriteria = true;
        }

        return hasCriteria ? criteria : new Criteria();
    }

    /**
     * Build MongoDB Query
     */
    public Query toQuery() {
        Query query = new Query();
        Criteria criteria = toCriteria();
        
        if (criteria.getCriteriaObject().size() > 0) {
            query.addCriteria(criteria);
        }
        
        return query;
    }

    /**
     * Test predicate
     */
    @Override
    public boolean test(NewAggregate aggregate) {
        if (name != null && !name.equals(aggregate.getName())) return false;
        if (nameContains != null && !aggregate.getName().toLowerCase().contains(nameContains.toLowerCase())) {
            return false;
        }
        return true;
    }
}
```

### **2.4 Tạo Domain Exception**

```java
// File: domain/exception/NewDomainException.java
package com.example.springgraphqlmongodb.domain.exception;

/**
 * Domain exception for new entity
 */
public class NewDomainException extends RuntimeException {
    
    public NewDomainException(String message) {
        super(message);
    }
    
    public NewDomainException(String message, Throwable cause) {
        super(message, cause);
    }
}
```

---

## 🔍 **Bước 3: Tạo Application Layer**

### **3.1 Tạo Query Service**

```java
// File: application/query/NewQueryService.java
package com.example.springgraphqlmongodb.application.query;

import com.example.springgraphqlmongodb.domain.aggregate.NewAggregate;
import com.example.springgraphqlmongodb.domain.specification.NewSpecification;
import com.example.springgraphqlmongodb.domain.valueobject.NewValueObject;
import com.example.springgraphqlmongodb.infrastructure.repository.NewQueryRepository;
import graphql.schema.DataFetchingEnvironment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class NewQueryService {

    private final NewQueryRepository newQueryRepository;

    /**
     * Find by ID with dynamic projection
     */
    public NewAggregate findById(NewValueObject id, DataFetchingEnvironment environment) {
        log.debug("Finding new entity by ID: {}", id);
        return newQueryRepository.findByIdWithProjection(id, environment)
                .orElseThrow(() -> new NewNotFoundException("Entity not found with ID: " + id));
    }

    /**
     * Search with specifications
     */
    public Page<NewAggregate> searchEntities(
            NewSpecification specification,
            Pageable pageable,
            DataFetchingEnvironment environment) {
        
        log.debug("Searching entities with specification: {}", specification);
        return newQueryRepository.findBySpecification(specification, pageable, environment);
    }

    /**
     * Count entities
     */
    public long countEntities(NewSpecification specification) {
        return newQueryRepository.countBySpecification(specification);
    }
}
```

---

## 🔧 **Bước 4: Tạo Infrastructure Layer**

### **4.1 Tạo Repository Interface**

```java
// File: infrastructure/repository/NewQueryRepository.java
package com.example.springgraphqlmongodb.infrastructure.repository;

import com.example.springgraphqlmongodb.domain.aggregate.NewAggregate;
import com.example.springgraphqlmongodb.domain.specification.NewSpecification;
import com.example.springgraphqlmongodb.domain.valueobject.NewValueObject;
import graphql.schema.DataFetchingEnvironment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

/**
 * Repository interface for New entity query operations
 */
public interface NewQueryRepository {

    /**
     * Find by ID with dynamic projection
     */
    Optional<NewAggregate> findByIdWithProjection(NewValueObject id, DataFetchingEnvironment environment);

    /**
     * Find by specification with pagination
     */
    Page<NewAggregate> findBySpecification(NewSpecification specification, Pageable pageable, DataFetchingEnvironment environment);

    /**
     * Count by specification
     */
    long countBySpecification(NewSpecification specification);

    /**
     * Check if exists by ID
     */
    boolean existsById(NewValueObject id);
}
```

### **4.2 Tạo Repository Implementation**

```java
// File: infrastructure/repository/MongoNewQueryRepository.java
package com.example.springgraphqlmongodb.infrastructure.repository;

import com.example.springgraphqlmongodb.domain.aggregate.NewAggregate;
import com.example.springgraphqlmongodb.domain.specification.NewSpecification;
import com.example.springgraphqlmongodb.domain.valueobject.NewValueObject;
import com.example.springgraphqlmongodb.infrastructure.mapper.NewMapper;
import com.example.springgraphqlmongodb.infrastructure.query.NewQueryBuilder;
import com.example.springgraphqlmongodb.model.NewEntity;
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

@Repository
@RequiredArgsConstructor
@Slf4j
public class MongoNewQueryRepository implements NewQueryRepository {

    private final MongoTemplate mongoTemplate;
    private final NewMapper newMapper;
    private static final String COLLECTION_NAME = "new_entity";

    @Override
    public Optional<NewAggregate> findByIdWithProjection(NewValueObject id, DataFetchingEnvironment environment) {
        try {
            log.debug("Finding entity with ID: {} and projection", id);

            Query query = NewQueryBuilder.builder()
                    .withId(id)
                    .withGraphQLEnvironment(environment)
                    .buildFindByIdQuery();

            NewEntity entity = mongoTemplate.findOne(query, NewEntity.class, COLLECTION_NAME);
            
            return Optional.ofNullable(entity)
                    .map(newMapper::toAggregate);

        } catch (Exception e) {
            log.error("Error finding entity with ID: {}", id, e);
            return Optional.empty();
        }
    }

    @Override
    public Page<NewAggregate> findBySpecification(NewSpecification specification, Pageable pageable, DataFetchingEnvironment environment) {
        try {
            log.debug("Searching entities with specification: {}", specification);

            Query query = NewQueryBuilder.builder()
                    .withSpecification(specification)
                    .withPagination(pageable.getPageNumber(), pageable.getPageSize())
                    .withSorting(pageable.getSort().toString().split(":")[0], 
                               pageable.getSort().isAscending() ? 
                               org.springframework.data.domain.Sort.Direction.ASC : 
                               org.springframework.data.domain.Sort.Direction.DESC)
                    .withGraphQLEnvironment(environment)
                    .buildSearchQuery();

            List<NewEntity> entities = mongoTemplate.find(query, NewEntity.class, COLLECTION_NAME);
            List<NewAggregate> aggregates = entities.stream()
                    .map(newMapper::toAggregate)
                    .collect(Collectors.toList());

            long totalCount = countBySpecification(specification);

            return new PageImpl<>(aggregates, pageable, totalCount);

        } catch (Exception e) {
            log.error("Error searching entities", e);
            throw new RuntimeException("Failed to search entities", e);
        }
    }

    @Override
    public long countBySpecification(NewSpecification specification) {
        try {
            Query query = NewQueryBuilder.builder()
                    .withSpecification(specification)
                    .buildCountQuery();

            return mongoTemplate.count(query, COLLECTION_NAME);

        } catch (Exception e) {
            log.error("Error counting entities", e);
            throw new RuntimeException("Failed to count entities", e);
        }
    }

    @Override
    public boolean existsById(NewValueObject id) {
        try {
            Query query = NewQueryBuilder.builder()
                    .withId(id)
                    .buildFindByIdQuery();

            return mongoTemplate.exists(query, COLLECTION_NAME);

        } catch (Exception e) {
            log.error("Error checking if entity exists with ID: {}", id, e);
            return false;
        }
    }
}
```

### **4.3 Tạo Mapper**

```java
// File: infrastructure/mapper/NewMapper.java
package com.example.springgraphqlmongodb.infrastructure.mapper;

import com.example.springgraphqlmongodb.domain.aggregate.NewAggregate;
import com.example.springgraphqlmongodb.domain.valueobject.NewValueObject;
import com.example.springgraphqlmongodb.model.NewEntity;
import com.example.springgraphqlmongodb.model.dto.NewFilter;
import com.example.springgraphqlmongodb.model.dto.NewSearchResult;
import com.example.springgraphqlmongodb.model.dto.PaginationInput;
import com.example.springgraphqlmongodb.model.dto.SortInput;
import com.example.springgraphqlmongodb.domain.specification.NewSpecification;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@Mapper
public interface NewMapper {
    
    NewMapper INSTANCE = Mappers.getMapper(NewMapper.class);
    
    /**
     * Convert domain aggregate to MongoDB entity
     */
    @Mapping(target = "id", source = "id.value")
    NewEntity toEntity(NewAggregate aggregate);
    
    /**
     * Convert MongoDB entity to domain aggregate
     */
    @Mapping(target = "id", expression = "java(new NewValueObject(entity.getId()))")
    NewAggregate toAggregate(NewEntity entity);
    
    /**
     * Convert filter DTO to domain specification
     */
    NewSpecification toSpecification(NewFilter filter);
    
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
    default NewSearchResult toSearchResult(Page<NewAggregate> page) {
        NewSearchResult result = new NewSearchResult();
        result.setEntities(page.getContent().stream()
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
```

### **4.4 Tạo Query Builder**

```java
// File: infrastructure/query/NewQueryBuilder.java
package com.example.springgraphqlmongodb.infrastructure.query;

import com.example.springgraphqlmongodb.domain.valueobject.NewValueObject;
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
public class NewQueryBuilder {
    
    private NewValueObject id;
    private NewSpecification specification;
    private Pageable pageable;
    private DataFetchingEnvironment environment;
    private Document projection;
    
    /**
     * Build query for finding by ID
     */
    public Query buildFindByIdQuery() {
        if (id == null) {
            throw new IllegalArgumentException("Entity ID is required");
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
    
    // Fluent API methods
    public static NewQueryBuilderBuilder builder() {
        return new NewQueryBuilderBuilder();
    }
    
    public NewQueryBuilder withId(NewValueObject id) {
        this.id = id;
        return this;
    }
    
    public NewQueryBuilder withSpecification(NewSpecification specification) {
        this.specification = specification;
        return this;
    }
    
    public NewQueryBuilder withPagination(int page, int size) {
        this.pageable = PageRequest.of(page, size);
        return this;
    }
    
    public NewQueryBuilder withSorting(String field, Sort.Direction direction) {
        Sort sort = Sort.by(direction, field);
        if (this.pageable == null) {
            this.pageable = PageRequest.of(0, 10, sort);
        } else {
            this.pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
        }
        return this;
    }
    
    public NewQueryBuilder withGraphQLEnvironment(DataFetchingEnvironment environment) {
        this.environment = environment;
        this.projection = extractProjection(environment);
        return this;
    }
}
```

---

## 📊 **Bước 5: Tạo Model Layer**

### **5.1 Tạo MongoDB Entity**

```java
// File: model/NewEntity.java
package com.example.springgraphqlmongodb.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 * New entity model for MongoDB
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "new_entity")
public class NewEntity {
    
    @Id
    private String id;
    
    @Field("name")
    private String name;
    
    @Field("description")
    private String description;
}
```

### **5.2 Tạo DTOs**

```java
// File: model/dto/NewFilter.java
package com.example.springgraphqlmongodb.model.dto;

import lombok.Data;

/**
 * Filter DTO for new entity search
 */
@Data
public class NewFilter {
    private String name;
    private String nameContains;
}
```

```java
// File: model/dto/NewSearchResult.java
package com.example.springgraphqlmongodb.model.dto;

import com.example.springgraphqlmongodb.model.NewEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Search result DTO for new entity search
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NewSearchResult {
    private List<NewEntity> entities;
    private int totalCount;
    private int page;
    private int size;
    private int totalPages;
    private boolean hasNext;
    private boolean hasPrevious;
    
    /**
     * Calculate derived fields
     */
    public void calculateDerivedFields() {
        if (size > 0) {
            totalPages = (int) Math.ceil((double) totalCount / size);
        } else {
            totalPages = 0;
        }
        
        hasNext = page < totalPages;
        hasPrevious = page > 1;
    }
}
```

---

## 🌐 **Bước 6: Tạo GraphQL Layer**

### **6.1 Tạo GraphQL Resolver**

```java
// File: graphql/NewResolver.java
package com.example.springgraphqlmongodb.graphql;

import com.example.springgraphqlmongodb.application.query.NewQueryService;
import com.example.springgraphqlmongodb.domain.aggregate.NewAggregate;
import com.example.springgraphqlmongodb.domain.valueobject.NewValueObject;
import com.example.springgraphqlmongodb.infrastructure.mapper.NewMapper;
import com.example.springgraphqlmongodb.model.NewEntity;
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
 * GraphQL resolver for New entity operations
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class NewResolver {

    private final NewQueryService newQueryService;
    private final NewMapper newMapper;

    /**
     * GraphQL query to get entity information by ID
     */
    @QueryMapping
    public NewEntity newInfo(@Argument String id, DataFetchingEnvironment environment) {
        log.info("Processing newInfo query for ID: {}", id);
        
        NewValueObject entityId = new NewValueObject(id);
        NewAggregate aggregate = newQueryService.findById(entityId, environment);
        
        return newMapper.toEntity(aggregate);
    }

    /**
     * GraphQL query to search entities with multiple conditions
     */
    @QueryMapping
    public NewSearchResult searchNews(
            @Argument NewFilter filter,
            @Argument PaginationInput pagination,
            @Argument SortInput sort,
            DataFetchingEnvironment environment) {
        
        log.info("Processing searchNews query with filter: {}", filter);
        
        // Set default values if not provided
        if (pagination == null) {
            pagination = new PaginationInput();
        }
        if (sort == null) {
            sort = new SortInput();
        }
        
        // Convert DTOs to domain objects
        NewSpecification specification = newMapper.toSpecification(filter);
        Pageable pageable = newMapper.toPageable(pagination, sort);
        
        // Search using domain service
        Page<NewAggregate> page = newQueryService.searchEntities(specification, pageable, environment);
        
        // Convert back to DTO
        return newMapper.toSearchResult(page);
    }
}
```

---

## 📝 **Bước 7: Cập nhật GraphQL Schema**

```graphql
# File: resources/graphql/schema.graphqls

# Add to existing schema
type Query {
    # Existing queries...
    branchInfo(id: ID!): Branch
    searchBranches(filter: BranchFilter, pagination: PaginationInput, sort: SortInput): BranchSearchResult
    
    # New queries
    newInfo(id: ID!): NewEntity
    searchNews(filter: NewFilter, pagination: PaginationInput, sort: SortInput): NewSearchResult
}

# New types
type NewEntity {
    id: ID!
    name: String
    description: String
}

input NewFilter {
    name: String
    nameContains: String
}

type NewSearchResult {
    entities: [NewEntity!]!
    totalCount: Int!
    page: Int!
    size: Int!
    totalPages: Int!
    hasNext: Boolean!
    hasPrevious: Boolean!
}
```

---

## 🎯 **Bước 8: Testing**

### **8.1 Test GraphQL Query**

```bash
# Test new entity query
curl -X POST http://localhost:8080/api/v1/graphql \
  -H "Content-Type: application/json" \
  -d '{
    "query": "query { newInfo(id: \"new1\") { name description } }"
  }'
```

### **8.2 Test Search Query**

```bash
# Test search query
curl -X POST http://localhost:8080/api/v1/graphql \
  -H "Content-Type: application/json" \
  -d '{
    "query": "query { searchNews(filter: { nameContains: \"test\" }) { entities { id name } totalCount } }"
  }'
```

---

## 📋 **Checklist tạo file mới**

### ✅ **Domain Layer**
- [ ] Value Object với validation
- [ ] Aggregate với business rules
- [ ] Specification với MongoDB criteria
- [ ] Domain exceptions

### ✅ **Application Layer**
- [ ] Query Service với @Transactional(readOnly = true)
- [ ] Proper logging và error handling

### ✅ **Infrastructure Layer**
- [ ] Repository interface
- [ ] Repository implementation với MongoTemplate
- [ ] Mapper với MapStruct
- [ ] Query Builder với fluent API

### ✅ **Model Layer**
- [ ] MongoDB entity với @Document
- [ ] DTOs cho input/output
- [ ] Search result DTO

### ✅ **GraphQL Layer**
- [ ] Resolver với @QueryMapping
- [ ] Proper error handling
- [ ] Logging

### ✅ **Schema**
- [ ] GraphQL schema definitions
- [ ] Input types
- [ ] Output types

### ✅ **Testing**
- [ ] GraphQL queries test
- [ ] Error scenarios test
- [ ] Integration test

---

## 🚀 **Best Practices**

### **1. Naming Conventions**
- **Classes**: PascalCase (NewEntity, NewResolver)
- **Methods**: camelCase (findById, searchEntities)
- **Variables**: camelCase (entityId, specification)
- **Constants**: UPPER_SNAKE_CASE (COLLECTION_NAME)

### **2. Package Structure**
- **Domain**: Pure business logic, no dependencies
- **Application**: Use cases, depends on domain
- **Infrastructure**: Technical concerns, depends on domain
- **GraphQL**: API interface, depends on application

### **3. Error Handling**
- **Domain Exceptions**: Business rule violations
- **Validation Errors**: Input validation failures
- **Not Found Errors**: Resource not found
- **Global Handler**: Centralized error processing

### **4. Logging**
- **Debug**: Detailed information for debugging
- **Info**: Important business events
- **Warn**: Potentially harmful situations
- **Error**: Error events that might still allow the application to continue

### **5. Performance**
- **Dynamic Projection**: Only fetch requested fields
- **Pagination**: Limit result sets
- **Indexing**: Proper MongoDB indexes
- **Caching**: Consider caching for frequently accessed data

---

## 🎉 **Summary**

Quy trình tạo file code trong project:

1. **Domain Layer** → Business logic và rules
2. **Application Layer** → Use cases và orchestration
3. **Infrastructure Layer** → Technical implementation
4. **Model Layer** → Data models và DTOs
5. **GraphQL Layer** → API interface
6. **Schema** → GraphQL definitions
7. **Testing** → Verify functionality

Mỗi layer có trách nhiệm rõ ràng và tuân thủ Clean Architecture principles! 🚀
