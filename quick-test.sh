#!/bin/bash

# Quick GraphQL API Test
# Copy and paste these commands to test the API

echo "🚀 Quick GraphQL API Test"
echo "=========================="
echo ""

echo "1️⃣ Basic Query - Get Branch by ID:"
echo "curl -X POST http://localhost:8080/api/v1/graphql -H \"Content-Type: application/json\" -d '{\"query\": \"query { branchInfo(id: \\\"b1\\\") { name manager } }\"}'"
echo ""

echo "2️⃣ Search Branches:"
echo "curl -X POST http://localhost:8080/api/v1/graphql -H \"Content-Type: application/json\" -d '{\"query\": \"query { searchBranches { branches { id name } totalCount } }\"}'"
echo ""

echo "3️⃣ Search by Region:"
echo "curl -X POST http://localhost:8080/api/v1/graphql -H \"Content-Type: application/json\" -d '{\"query\": \"query { searchBranches(filter: { region: \\\"Miền Bắc\\\" }) { branches { id name } totalCount } }\"}'"
echo ""

echo "4️⃣ Search with Pagination:"
echo "curl -X POST http://localhost:8080/api/v1/graphql -H \"Content-Type: application/json\" -d '{\"query\": \"query { searchBranches(pagination: { page: 1, size: 2 }) { branches { id name } totalCount page size totalPages hasNext hasPrevious } }\"}'"
echo ""

echo "5️⃣ Error Test - Not Found:"
echo "curl -X POST http://localhost:8080/api/v1/graphql -H \"Content-Type: application/json\" -d '{\"query\": \"query { branchInfo(id: \\\"invalid\\\") { name } }\"}'"
echo ""

echo "6️⃣ Variables Example:"
echo "curl -X POST http://localhost:8080/api/v1/graphql -H \"Content-Type: application/json\" -d '{\"query\": \"query GetBranch($id: ID!) { branchInfo(id: $id) { name } }\", \"variables\": { \"id\": \"b1\" }}'"
echo ""

echo "💡 Alternative: Use GraphiQL at http://localhost:8080/graphiql"
echo "📊 Test Data: Insert MongoDB documents with _id: b1, b2, b3, b4, b5"
