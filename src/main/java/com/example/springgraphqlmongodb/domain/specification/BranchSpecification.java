package com.example.springgraphqlmongodb.domain.specification;

import com.example.springgraphqlmongodb.domain.aggregate.BranchAggregate;
import lombok.Builder;
import lombok.Data;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.util.function.Predicate;

/**
 * Specification Pattern - DDD pattern
 * Encapsulates business rules for querying
 */
@Data
@Builder
public class BranchSpecification implements Predicate<BranchAggregate> {

    private String name;
    private String region;
    private String manager;
    private String address;
    private String phone;
    private String nameContains;
    private String addressContains;
    private String managerContains;

    /**
     * Build MongoDB Criteria from specification
     */
    public Criteria toCriteria() {
        Criteria criteria = new Criteria();
        boolean hasCriteria = false;

        // Exact match criteria
        if (name != null && !name.trim().isEmpty()) {
            criteria.and("name").is(name);
            hasCriteria = true;
        }

        if (region != null && !region.trim().isEmpty()) {
            criteria.and("region").is(region);
            hasCriteria = true;
        }

        if (manager != null && !manager.trim().isEmpty()) {
            criteria.and("manager").is(manager);
            hasCriteria = true;
        }

        if (address != null && !address.trim().isEmpty()) {
            criteria.and("address").is(address);
            hasCriteria = true;
        }

        if (phone != null && !phone.trim().isEmpty()) {
            criteria.and("phone").is(phone);
            hasCriteria = true;
        }

        // Contains criteria (case-insensitive regex)
        if (nameContains != null && !nameContains.trim().isEmpty()) {
            criteria.and("name").regex(nameContains, "i");
            hasCriteria = true;
        }

        if (addressContains != null && !addressContains.trim().isEmpty()) {
            criteria.and("address").regex(addressContains, "i");
            hasCriteria = true;
        }

        if (managerContains != null && !managerContains.trim().isEmpty()) {
            criteria.and("manager").regex(managerContains, "i");
            hasCriteria = true;
        }

        return hasCriteria ? criteria : new Criteria();
    }

    /**
     * Build MongoDB Query from specification
     */
    public Query toQuery() {
        Criteria criteria = toCriteria();
        Query query = new Query();
        
        if (criteria.getCriteriaObject().size() > 0) {
            query.addCriteria(criteria);
        }
        
        return query;
    }

    /**
     * Test if aggregate matches specification (for in-memory filtering)
     */
    @Override
    public boolean test(BranchAggregate branch) {
        if (name != null && !name.equals(branch.getName())) return false;
        if (region != null && !region.equals(branch.getRegion())) return false;
        if (manager != null && !manager.equals(branch.getManager())) return false;
        if (address != null && !address.equals(branch.getAddress())) return false;
        if (phone != null && !phone.equals(branch.getPhone())) return false;
        
        if (nameContains != null && !branch.getName().toLowerCase().contains(nameContains.toLowerCase())) {
            return false;
        }
        if (addressContains != null && !branch.getAddress().toLowerCase().contains(addressContains.toLowerCase())) {
            return false;
        }
        if (managerContains != null && !branch.getManager().toLowerCase().contains(managerContains.toLowerCase())) {
            return false;
        }
        
        return true;
    }

    /**
     * Combine specifications with AND logic
     */
    public BranchSpecification and(BranchSpecification other) {
        return BranchSpecification.builder()
                .name(this.name != null ? this.name : other.name)
                .region(this.region != null ? this.region : other.region)
                .manager(this.manager != null ? this.manager : other.manager)
                .address(this.address != null ? this.address : other.address)
                .phone(this.phone != null ? this.phone : other.phone)
                .nameContains(this.nameContains != null ? this.nameContains : other.nameContains)
                .addressContains(this.addressContains != null ? this.addressContains : other.addressContains)
                .managerContains(this.managerContains != null ? this.managerContains : other.managerContains)
                .build();
    }
}
