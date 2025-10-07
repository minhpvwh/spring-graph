#!/bin/bash

# GraphQL Test Script
# Usage: ./test-graphql.sh

BASE_URL="http://localhost:8080/api/v1/graphql"
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo -e "${YELLOW}🚀 Testing GraphQL Default Endpoint: $BASE_URL${NC}"
echo "=================================================="

# Test 1: Basic Query
echo -e "\n${YELLOW}Test 1: Basic Query - Get Branch by ID${NC}"
curl -X POST "$BASE_URL" \
  -H "Content-Type: application/json" \
  -d '{
    "query": "query { branchInfo(id: \"b1\") { name manager } }"
  }' | jq '.'

# Test 2: All Fields Query
echo -e "\n${YELLOW}Test 2: All Fields Query${NC}"
curl -X POST "$BASE_URL" \
  -H "Content-Type: application/json" \
  -d '{
    "query": "query { branchInfo(id: \"b1\") { id name address phone manager region } }"
  }' | jq '.'

# Test 3: Search with Filter
echo -e "\n${YELLOW}Test 3: Search Branches by Region${NC}"
curl -X POST "$BASE_URL" \
  -H "Content-Type: application/json" \
  -d '{
    "query": "query { searchBranches(filter: { region: \"Miền Bắc\" }) { branches { id name manager } totalCount } }"
  }' | jq '.'

# Test 4: Search with Contains
echo -e "\n${YELLOW}Test 4: Search with Name Contains${NC}"
curl -X POST "$BASE_URL" \
  -H "Content-Type: application/json" \
  -d '{
    "query": "query { searchBranches(filter: { nameContains: \"Hà Nội\" }) { branches { id name address manager } totalCount } }"
  }' | jq '.'

# Test 5: Pagination
echo -e "\n${YELLOW}Test 5: Search with Pagination${NC}"
curl -X POST "$BASE_URL" \
  -H "Content-Type: application/json" \
  -d '{
    "query": "query { searchBranches(pagination: { page: 1, size: 2 }) { branches { id name } totalCount page size totalPages hasNext hasPrevious } }"
  }' | jq '.'

# Test 6: Sorting
echo -e "\n${YELLOW}Test 6: Search with Sorting${NC}"
curl -X POST "$BASE_URL" \
  -H "Content-Type: application/json" \
  -d '{
    "query": "query { searchBranches(sort: { field: \"name\", direction: ASC }) { branches { id name region } } }"
  }' | jq '.'

# Test 7: Complex Search
echo -e "\n${YELLOW}Test 7: Complex Search with Multiple Filters${NC}"
curl -X POST "$BASE_URL" \
  -H "Content-Type: application/json" \
  -d '{
    "query": "query { searchBranches(filter: { region: \"Miền Bắc\", managerContains: \"Nguyễn\" }, pagination: { page: 1, size: 10 }, sort: { field: \"name\", direction: ASC }) { branches { id name address phone manager region } totalCount page size totalPages hasNext hasPrevious } }"
  }' | jq '.'

# Test 8: Error - Not Found
echo -e "\n${YELLOW}Test 8: Error Handling - Branch Not Found${NC}"
curl -X POST "$BASE_URL" \
  -H "Content-Type: application/json" \
  -d '{
    "query": "query { branchInfo(id: \"nonexistent\") { name } }"
  }' | jq '.'

# Test 9: Error - Invalid ID
echo -e "\n${YELLOW}Test 9: Error Handling - Invalid ID${NC}"
curl -X POST "$BASE_URL" \
  -H "Content-Type: application/json" \
  -d '{
    "query": "query { branchInfo(id: \"\") { name } }"
  }' | jq '.'

# Test 10: Variables
echo -e "\n${YELLOW}Test 10: Query with Variables${NC}"
curl -X POST "$BASE_URL" \
  -H "Content-Type: application/json" \
  -d '{
    "query": "query GetBranch($id: ID!) { branchInfo(id: $id) { name manager } }",
    "variables": { "id": "b1" }
  }' | jq '.'

echo -e "\n${GREEN}✅ All tests completed!${NC}"
echo -e "${YELLOW}💡 Tip: Use GraphiQL at http://localhost:8080/graphiql for interactive testing${NC}"
