#!/bin/bash

# GraphQL API Curl Examples
# Base URL: http://localhost:8080/api/v1/graphql

BASE_URL="http://localhost:8080/api/v1/graphql"
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo -e "${BLUE}🚀 GraphQL API Curl Examples${NC}"
echo "=================================="
echo -e "Base URL: ${YELLOW}$BASE_URL${NC}"
echo ""

# Example 1: Basic Query - Get Branch by ID
echo -e "${GREEN}📝 Example 1: Get Branch by ID${NC}"
echo "curl -X POST $BASE_URL \\"
echo "  -H \"Content-Type: application/json\" \\"
echo "  -d '{\"query\": \"query { branchInfo(id: \\\"b1\\\") { name manager } }\"}'"
echo ""

curl -X POST "$BASE_URL" \
  -H "Content-Type: application/json" \
  -d '{"query": "query { branchInfo(id: \"b1\") { name manager } }"}' | jq '.'

echo ""
echo "----------------------------------"
echo ""

# Example 2: Get All Fields
echo -e "${GREEN}📝 Example 2: Get All Fields${NC}"
echo "curl -X POST $BASE_URL \\"
echo "  -H \"Content-Type: application/json\" \\"
echo "  -d '{\"query\": \"query { branchInfo(id: \\\"b1\\\") { id name address phone manager region } }\"}'"
echo ""

curl -X POST "$BASE_URL" \
  -H "Content-Type: application/json" \
  -d '{"query": "query { branchInfo(id: \"b1\") { id name address phone manager region } }"}' | jq '.'

echo ""
echo "----------------------------------"
echo ""

# Example 3: Search by Region
echo -e "${GREEN}📝 Example 3: Search by Region${NC}"
echo "curl -X POST $BASE_URL \\"
echo "  -H \"Content-Type: application/json\" \\"
echo "  -d '{\"query\": \"query { searchBranches(filter: { region: \\\"Miền Bắc\\\" }) { branches { id name manager } totalCount } }\"}'"
echo ""

curl -X POST "$BASE_URL" \
  -H "Content-Type: application/json" \
  -d '{"query": "query { searchBranches(filter: { region: \"Miền Bắc\" }) { branches { id name manager } totalCount } }"}' | jq '.'

echo ""
echo "----------------------------------"
echo ""

# Example 4: Search with Partial Match
echo -e "${GREEN}📝 Example 4: Search with Partial Match${NC}"
echo "curl -X POST $BASE_URL \\"
echo "  -H \"Content-Type: application/json\" \\"
echo "  -d '{\"query\": \"query { searchBranches(filter: { nameContains: \\\"Hà Nội\\\" }) { branches { id name address manager } totalCount } }\"}'"
echo ""

curl -X POST "$BASE_URL" \
  -H "Content-Type: application/json" \
  -d '{"query": "query { searchBranches(filter: { nameContains: \"Hà Nội\" }) { branches { id name address manager } totalCount } }"}' | jq '.'

echo ""
echo "----------------------------------"
echo ""

# Example 5: Search with Pagination
echo -e "${GREEN}📝 Example 5: Search with Pagination${NC}"
echo "curl -X POST $BASE_URL \\"
echo "  -H \"Content-Type: application/json\" \\"
echo "  -d '{\"query\": \"query { searchBranches(pagination: { page: 1, size: 2 }) { branches { id name } totalCount page size totalPages hasNext hasPrevious } }\"}'"
echo ""

curl -X POST "$BASE_URL" \
  -H "Content-Type: application/json" \
  -d '{"query": "query { searchBranches(pagination: { page: 1, size: 2 }) { branches { id name } totalCount page size totalPages hasNext hasPrevious } }"}' | jq '.'

echo ""
echo "----------------------------------"
echo ""

# Example 6: Search with Sorting
echo -e "${GREEN}📝 Example 6: Search with Sorting${NC}"
echo "curl -X POST $BASE_URL \\"
echo "  -H \"Content-Type: application/json\" \\"
echo "  -d '{\"query\": \"query { searchBranches(sort: { field: \\\"name\\\", direction: ASC }) { branches { id name region } } }\"}'"
echo ""

curl -X POST "$BASE_URL" \
  -H "Content-Type: application/json" \
  -d '{"query": "query { searchBranches(sort: { field: \"name\", direction: ASC }) { branches { id name region } } }"}' | jq '.'

echo ""
echo "----------------------------------"
echo ""

# Example 7: Complex Search
echo -e "${GREEN}📝 Example 7: Complex Search${NC}"
echo "curl -X POST $BASE_URL \\"
echo "  -H \"Content-Type: application/json\" \\"
echo "  -d '{\"query\": \"query { searchBranches(filter: { region: \\\"Miền Bắc\\\", managerContains: \\\"Nguyễn\\\" }, pagination: { page: 1, size: 10 }, sort: { field: \\\"name\\\", direction: ASC }) { branches { id name address phone manager region } totalCount page size totalPages hasNext hasPrevious } }\"}'"
echo ""

curl -X POST "$BASE_URL" \
  -H "Content-Type: application/json" \
  -d '{"query": "query { searchBranches(filter: { region: \"Miền Bắc\", managerContains: \"Nguyễn\" }, pagination: { page: 1, size: 10 }, sort: { field: \"name\", direction: ASC }) { branches { id name address phone manager region } totalCount page size totalPages hasNext hasPrevious } }"}' | jq '.'

echo ""
echo "----------------------------------"
echo ""

# Example 8: Error - Not Found
echo -e "${GREEN}📝 Example 8: Error - Branch Not Found${NC}"
echo "curl -X POST $BASE_URL \\"
echo "  -H \"Content-Type: application/json\" \\"
echo "  -d '{\"query\": \"query { branchInfo(id: \\\"nonexistent\\\") { name } }\"}'"
echo ""

curl -X POST "$BASE_URL" \
  -H "Content-Type: application/json" \
  -d '{"query": "query { branchInfo(id: \"nonexistent\") { name } }"}' | jq '.'

echo ""
echo "----------------------------------"
echo ""

# Example 9: Error - Invalid ID
echo -e "${GREEN}📝 Example 9: Error - Invalid ID${NC}"
echo "curl -X POST $BASE_URL \\"
echo "  -H \"Content-Type: application/json\" \\"
echo "  -d '{\"query\": \"query { branchInfo(id: \\\"\\\") { name } }\"}'"
echo ""

curl -X POST "$BASE_URL" \
  -H "Content-Type: application/json" \
  -d '{"query": "query { branchInfo(id: \"\") { name } }"}' | jq '.'

echo ""
echo "----------------------------------"
echo ""

# Example 10: Variables
echo -e "${GREEN}📝 Example 10: Using Variables${NC}"
echo "curl -X POST $BASE_URL \\"
echo "  -H \"Content-Type: application/json\" \\"
echo "  -d '{\"query\": \"query GetBranch($id: ID!) { branchInfo(id: $id) { name manager } }\", \"variables\": { \"id\": \"b1\" }}'"
echo ""

curl -X POST "$BASE_URL" \
  -H "Content-Type: application/json" \
  -d '{"query": "query GetBranch($id: ID!) { branchInfo(id: $id) { name manager } }", "variables": { "id": "b1" }}' | jq '.'

echo ""
echo "----------------------------------"
echo ""

# Example 11: Multiple Queries
echo -e "${GREEN}📝 Example 11: Multiple Queries${NC}"
echo "curl -X POST $BASE_URL \\"
echo "  -H \"Content-Type: application/json\" \\"
echo "  -d '{\"query\": \"query GetBranches { branchInfo(id: \\\"b1\\\") { name } searchBranches { branches { id name } totalCount } }\", \"operationName\": \"GetBranches\"}'"
echo ""

curl -X POST "$BASE_URL" \
  -H "Content-Type: application/json" \
  -d '{"query": "query GetBranches { branchInfo(id: \"b1\") { name } searchBranches { branches { id name } totalCount } }", "operationName": "GetBranches"}' | jq '.'

echo ""
echo "----------------------------------"
echo ""

echo -e "${BLUE}✅ All examples completed!${NC}"
echo -e "${YELLOW}💡 Tip: Use GraphiQL at http://localhost:8080/graphiql for interactive testing${NC}"
