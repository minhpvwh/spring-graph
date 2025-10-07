# 🚀 GraphQL API Curl Commands

## 📍 **Base URL**
```
http://localhost:8080/api/v1/graphql
```

---

## 🔍 **1. Basic Query - Get Branch by ID**

```bash
curl -X POST http://localhost:8080/api/v1/graphql \
  -H "Content-Type: application/json" \
  -d '{"query": "query { branchInfo(id: \"b1\") { name manager } }"}'
```

**Expected Response:**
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

---

## 🔍 **2. Get All Fields**

```bash
curl -X POST http://localhost:8080/api/v1/graphql \
  -H "Content-Type: application/json" \
  -d '{"query": "query { branchInfo(id: \"b1\") { id name address phone manager region } }"}'
```

**Expected Response:**
```json
{
  "data": {
    "branchInfo": {
      "id": "b1",
      "name": "Chi nhánh Hà Nội",
      "address": "123 Đường ABC, Quận 1, Hà Nội",
      "phone": "024-1234-5678",
      "manager": "Nguyễn Văn A",
      "region": "Miền Bắc"
    }
  }
}
```

---

## 🔍 **3. Search by Region**

```bash
curl -X POST http://localhost:8080/api/v1/graphql \
  -H "Content-Type: application/json" \
  -d '{"query": "query { searchBranches(filter: { region: \"Miền Bắc\" }) { branches { id name manager } totalCount } }"}'
```

**Expected Response:**
```json
{
  "data": {
    "searchBranches": {
      "branches": [
        {
          "id": "b1",
          "name": "Chi nhánh Hà Nội",
          "manager": "Nguyễn Văn A"
        },
        {
          "id": "b3",
          "name": "Chi nhánh Hải Phòng",
          "manager": "Lê Văn C"
        }
      ],
      "totalCount": 2
    }
  }
}
```

---

## 🔍 **4. Search with Partial Match**

```bash
curl -X POST http://localhost:8080/api/v1/graphql \
  -H "Content-Type: application/json" \
  -d '{"query": "query { searchBranches(filter: { nameContains: \"Hà Nội\" }) { branches { id name address manager } totalCount } }"}'
```

**Expected Response:**
```json
{
  "data": {
    "searchBranches": {
      "branches": [
        {
          "id": "b1",
          "name": "Chi nhánh Hà Nội",
          "address": "123 Đường ABC, Quận 1, Hà Nội",
          "manager": "Nguyễn Văn A"
        }
      ],
      "totalCount": 1
    }
  }
}
```

---

## 🔍 **5. Search with Pagination**

```bash
curl -X POST http://localhost:8080/api/v1/graphql \
  -H "Content-Type: application/json" \
  -d '{"query": "query { searchBranches(pagination: { page: 1, size: 2 }) { branches { id name } totalCount page size totalPages hasNext hasPrevious } }"}'
```

**Expected Response:**
```json
{
  "data": {
    "searchBranches": {
      "branches": [
        {
          "id": "b1",
          "name": "Chi nhánh Hà Nội"
        },
        {
          "id": "b2",
          "name": "Chi nhánh TP.HCM"
        }
      ],
      "totalCount": 5,
      "page": 1,
      "size": 2,
      "totalPages": 3,
      "hasNext": true,
      "hasPrevious": false
    }
  }
}
```

---

## 🔍 **6. Search with Sorting**

```bash
curl -X POST http://localhost:8080/api/v1/graphql \
  -H "Content-Type: application/json" \
  -d '{"query": "query { searchBranches(sort: { field: \"name\", direction: ASC }) { branches { id name region } } }"}'
```

**Expected Response:**
```json
{
  "data": {
    "searchBranches": {
      "branches": [
        {
          "id": "b1",
          "name": "Chi nhánh Hà Nội",
          "region": "Miền Bắc"
        },
        {
          "id": "b3",
          "name": "Chi nhánh Hải Phòng",
          "region": "Miền Bắc"
        },
        {
          "id": "b2",
          "name": "Chi nhánh TP.HCM",
          "region": "Miền Nam"
        }
      ]
    }
  }
}
```

---

## 🔍 **7. Complex Search**

```bash
curl -X POST http://localhost:8080/api/v1/graphql \
  -H "Content-Type: application/json" \
  -d '{"query": "query { searchBranches(filter: { region: \"Miền Bắc\", managerContains: \"Nguyễn\" }, pagination: { page: 1, size: 10 }, sort: { field: \"name\", direction: ASC }) { branches { id name address phone manager region } totalCount page size totalPages hasNext hasPrevious } }"}'
```

**Expected Response:**
```json
{
  "data": {
    "searchBranches": {
      "branches": [
        {
          "id": "b1",
          "name": "Chi nhánh Hà Nội",
          "address": "123 Đường ABC, Quận 1, Hà Nội",
          "phone": "024-1234-5678",
          "manager": "Nguyễn Văn A",
          "region": "Miền Bắc"
        }
      ],
      "totalCount": 1,
      "page": 1,
      "size": 10,
      "totalPages": 1,
      "hasNext": false,
      "hasPrevious": false
    }
  }
}
```

---

## ❌ **8. Error - Branch Not Found**

```bash
curl -X POST http://localhost:8080/api/v1/graphql \
  -H "Content-Type: application/json" \
  -d '{"query": "query { branchInfo(id: \"nonexistent\") { name } }"}'
```

**Expected Response:**
```json
{
  "errors": [
    {
      "message": "Branch not found with ID: nonexistent",
      "locations": [
        {
          "line": 1,
          "column": 9
        }
      ],
      "path": [
        "branchInfo"
      ],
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

---

## ❌ **9. Error - Invalid ID**

```bash
curl -X POST http://localhost:8080/api/v1/graphql \
  -H "Content-Type: application/json" \
  -d '{"query": "query { branchInfo(id: \"\") { name } }"}'
```

**Expected Response:**
```json
{
  "errors": [
    {
      "message": "Branch ID cannot be null or empty",
      "locations": [
        {
          "line": 1,
          "column": 9
        }
      ],
      "path": [
        "branchInfo"
      ],
      "extensions": {
        "classification": "ValidationError"
      }
    }
  ],
  "data": {
    "branchInfo": null
  }
}
```

---

## 🔧 **10. Using Variables**

```bash
curl -X POST http://localhost:8080/api/v1/graphql \
  -H "Content-Type: application/json" \
  -d '{"query": "query GetBranch($id: ID!) { branchInfo(id: $id) { name manager } }", "variables": { "id": "b1" }}'
```

**Expected Response:**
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

---

## 🔧 **11. Multiple Queries**

```bash
curl -X POST http://localhost:8080/api/v1/graphql \
  -H "Content-Type: application/json" \
  -d '{"query": "query GetBranches { branchInfo(id: \"b1\") { name } searchBranches { branches { id name } totalCount } }", "operationName": "GetBranches"}'
```

**Expected Response:**
```json
{
  "data": {
    "branchInfo": {
      "name": "Chi nhánh Hà Nội"
    },
    "searchBranches": {
      "branches": [
        {
          "id": "b1",
          "name": "Chi nhánh Hà Nội"
        },
        {
          "id": "b2",
          "name": "Chi nhánh TP.HCM"
        }
      ],
      "totalCount": 5
    }
  }
}
```

---

## 🧪 **12. Test Data Setup**

Before testing, insert test data into MongoDB:

```javascript
// MongoDB shell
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
  },
  {
    _id: "b3",
    name: "Chi nhánh Hải Phòng",
    address: "789 Đường DEF, Quận Hồng Bàng, Hải Phòng",
    phone: "031-5555-1234",
    manager: "Lê Văn C",
    region: "Miền Bắc"
  },
  {
    _id: "b4",
    name: "Chi nhánh Đà Nẵng",
    address: "321 Đường GHI, Quận Hải Châu, Đà Nẵng",
    phone: "0236-7777-8888",
    manager: "Phạm Thị D",
    region: "Miền Trung"
  },
  {
    _id: "b5",
    name: "Chi nhánh Cần Thơ",
    address: "654 Đường JKL, Quận Ninh Kiều, Cần Thơ",
    phone: "0292-9999-0000",
    manager: "Hoàng Văn E",
    region: "Miền Nam"
  }
]);
```

---

## 🎯 **Quick Test Commands**

### **Simple Test:**
```bash
curl -X POST http://localhost:8080/api/v1/graphql \
  -H "Content-Type: application/json" \
  -d '{"query": "query { branchInfo(id: \"b1\") { name } }"}'
```

### **Search Test:**
```bash
curl -X POST http://localhost:8080/api/v1/graphql \
  -H "Content-Type: application/json" \
  -d '{"query": "query { searchBranches { branches { id name } totalCount } }"}'
```

### **Error Test:**
```bash
curl -X POST http://localhost:8080/api/v1/graphql \
  -H "Content-Type: application/json" \
  -d '{"query": "query { branchInfo(id: \"invalid\") { name } }"}'
```

---

## 🛠️ **Alternative Tools**

### **GraphiQL (Interactive):**
- **URL**: `http://localhost:8080/graphiql`
- **Endpoint**: `http://localhost:8080/api/v1/graphql`

### **Postman:**
- **Method**: POST
- **URL**: `http://localhost:8080/api/v1/graphql`
- **Headers**: `Content-Type: application/json`
- **Body**: Raw JSON with GraphQL query

### **HTTPie:**
```bash
http POST localhost:8080/api/v1/graphql \
  Content-Type:application/json \
  query='query { branchInfo(id: "b1") { name } }'
```

---

## 📝 **Notes**

- **Dynamic Projection**: Chỉ fetch các fields được request
- **Error Handling**: Structured error responses
- **Pagination**: Hỗ trợ full pagination
- **Filtering**: Exact match và partial match
- **Sorting**: ASC/DESC sorting
- **Variables**: Support GraphQL variables
- **Performance**: Optimized cho read operations
