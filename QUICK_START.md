# 🚀 Quick Start Guide

## 📍 **Default GraphQL Endpoint**

**URL**: `http://localhost:8080/api/v1/graphql`  
**Method**: `POST`  
**Content-Type**: `application/json`

---

## 🔥 **Quick Examples**

### **1. Get Single Branch**
```bash
curl -X POST http://localhost:8080/api/v1/graphql \
  -H "Content-Type: application/json" \
  -d '{"query": "query { branchInfo(id: \"b1\") { name manager } }"}'
```

**Response:**
```json
{
  "data": {
    "branchInfo": {
      "name": "Chi nhánh Hà Nội",
      "manager": "Nguyễn Văn A"
    }
  }
}
```

### **2. Search Branches**
```bash
curl -X POST http://localhost:8080/api/v1/graphql \
  -H "Content-Type: application/json" \
  -d '{"query": "query { searchBranches(filter: { region: \"Miền Bắc\" }) { branches { id name } totalCount } }"}'
```

**Response:**
```json
{
  "data": {
    "searchBranches": {
      "branches": [
        {"id": "b1", "name": "Chi nhánh Hà Nội"},
        {"id": "b3", "name": "Chi nhánh Hải Phòng"}
      ],
      "totalCount": 2
    }
  }
}
```

### **3. With Pagination**
```bash
curl -X POST http://localhost:8080/api/v1/graphql \
  -H "Content-Type: application/json" \
  -d '{"query": "query { searchBranches(pagination: { page: 1, size: 2 }) { branches { name } totalCount hasNext } }"}'
```

---

## 🛠️ **Setup Test Data**

```javascript
// MongoDB
db.branch.insertMany([
  {
    _id: "b1",
    name: "Chi nhánh Hà Nội",
    address: "123 Đường ABC, Quận 1, Hà Nội",
    phone: "024-1234-5678",
    manager: "Nguyễn Văn A",
    region: "Miền Bắc"
  },
  {
    _id: "b2", 
    name: "Chi nhánh TP.HCM",
    address: "456 Đường XYZ, Quận 3, TP.HCM",
    phone: "028-9876-5432",
    manager: "Trần Thị B",
    region: "Miền Nam"
  }
]);
```

---

## 🎯 **GraphiQL Interface**

**URL**: `http://localhost:8080/graphiql`  
**Endpoint**: `http://localhost:8080/api/v1/graphql`

---

## 📊 **Available Fields**

### **Branch Fields:**
- `id` - Branch ID
- `name` - Branch name  
- `address` - Branch address
- `phone` - Phone number
- `manager` - Manager name
- `region` - Region

### **Search Filters:**
- `name` - Exact name match
- `region` - Exact region match
- `manager` - Exact manager match
- `nameContains` - Partial name match
- `addressContains` - Partial address match
- `managerContains` - Partial manager match

### **Pagination:**
- `page` - Page number (default: 1)
- `size` - Page size (default: 10)

### **Sorting:**
- `field` - Field to sort by (default: "name")
- `direction` - ASC or DESC (default: ASC)

---

## 🔍 **Query Examples**

### **Basic Query**
```graphql
query {
  branchInfo(id: "b1") {
    name
    manager
  }
}
```

### **Search Query**
```graphql
query {
  searchBranches(filter: { region: "Miền Bắc" }) {
    branches {
      id
      name
      manager
    }
    totalCount
  }
}
```

### **Complex Query**
```graphql
query {
  searchBranches(
    filter: { nameContains: "Hà Nội" }
    pagination: { page: 1, size: 5 }
    sort: { field: "name", direction: ASC }
  ) {
    branches {
      id
      name
      address
      phone
      manager
      region
    }
    totalCount
    page
    size
    totalPages
    hasNext
    hasPrevious
  }
}
```

---

## ❌ **Error Examples**

### **Branch Not Found**
```json
{
  "errors": [
    {
      "message": "Branch not found with ID: nonexistent",
      "extensions": {
        "classification": "DataFetchingException"
      }
    }
  ],
  "data": {
    "branchInfo": null
  }
}
```

### **Validation Error**
```json
{
  "errors": [
    {
      "message": "Branch ID cannot be null or empty",
      "extensions": {
        "classification": "ValidationError"
      }
    }
  ]
}
```

---

## 🚀 **Run Tests**

```bash
# Make script executable
chmod +x test-graphql.sh

# Run all tests
./test-graphql.sh
```

---

## 📝 **Key Features**

✅ **Dynamic Projection** - Only fetch requested fields  
✅ **Multiple Filters** - Exact and partial matching  
✅ **Pagination** - Full pagination support  
✅ **Sorting** - Flexible sorting options  
✅ **Error Handling** - Structured error responses  
✅ **Variables** - GraphQL variables support  
✅ **Read-Only** - Optimized for read operations only  

---

## 🔗 **Available Endpoints**

- **GraphQL**: `/api/v1/graphql` (Default)
- **GraphiQL**: `/graphiql` (Interactive IDE)
