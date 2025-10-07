# 📝 GraphQL Input/Output Examples

## 🎯 Default Endpoint: `/api/v1/graphql`

### **Base URL**: `http://localhost:8080/api/v1/graphql`
### **Method**: `POST`
### **Content-Type**: `application/json`

---

## 🔍 **1. Query Single Branch by ID**

### **Input:**
```bash
curl -X POST http://localhost:8080/api/v1/graphql \
  -H "Content-Type: application/json" \
  -d '{
    "query": "query { branchInfo(id: \"b1\") { name manager } }"
  }'
```

### **Output:**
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

## 🔍 **2. Query All Fields of a Branch**

### **Input:**
```bash
curl -X POST http://localhost:8080/api/v1/graphql \
  -H "Content-Type: application/json" \
  -d '{
    "query": "query { branchInfo(id: \"b1\") { id name address phone manager region } }"
  }'
```

### **Output:**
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

## 🔍 **3. Search Branches with Filter**

### **Input:**
```bash
curl -X POST http://localhost:8080/api/v1/graphql \
  -H "Content-Type: application/json" \
  -d '{
    "query": "query { searchBranches(filter: { region: \"Miền Bắc\" }) { branches { id name manager } totalCount } }"
  }'
```

### **Output:**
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

## 🔍 **4. Search with Partial Match (Contains)**

### **Input:**
```bash
curl -X POST http://localhost:8080/api/v1/graphql \
  -H "Content-Type: application/json" \
  -d '{
    "query": "query { searchBranches(filter: { nameContains: \"Hà Nội\" }) { branches { id name address manager } totalCount } }"
  }'
```

### **Output:**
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

### **Input:**
```bash
curl -X POST http://localhost:8080/api/v1/graphql \
  -H "Content-Type: application/json" \
  -d '{
    "query": "query { searchBranches(pagination: { page: 1, size: 2 }) { branches { id name } totalCount page size totalPages hasNext hasPrevious } }"
  }'
```

### **Output:**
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

### **Input:**
```bash
curl -X POST http://localhost:8080/api/v1/graphql \
  -H "Content-Type: application/json" \
  -d '{
    "query": "query { searchBranches(sort: { field: \"name\", direction: ASC }) { branches { id name region } } }"
  }'
```

### **Output:**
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

## 🔍 **7. Complex Search with Multiple Filters**

### **Input:**
```bash
curl -X POST http://localhost:8080/api/v1/graphql \
  -H "Content-Type: application/json" \
  -d '{
    "query": "query { searchBranches(filter: { region: \"Miền Bắc\", managerContains: \"Nguyễn\" }, pagination: { page: 1, size: 10 }, sort: { field: \"name\", direction: ASC }) { branches { id name address phone manager region } totalCount page size totalPages hasNext hasPrevious } }"
  }'
```

### **Output:**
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

## ❌ **8. Error Examples**

### **Branch Not Found**

#### **Input:**
```bash
curl -X POST http://localhost:8080/api/v1/graphql \
  -H "Content-Type: application/json" \
  -d '{
    "query": "query { branchInfo(id: \"nonexistent\") { name } }"
  }'
```

#### **Output:**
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

### **Invalid ID Format**

#### **Input:**
```bash
curl -X POST http://localhost:8080/api/v1/graphql \
  -H "Content-Type: application/json" \
  -d '{
    "query": "query { branchInfo(id: \"\") { name } }"
  }'
```

#### **Output:**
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

### **Invalid Pagination**

#### **Input:**
```bash
curl -X POST http://localhost:8080/api/v1/graphql \
  -H "Content-Type: application/json" \
  -d '{
    "query": "query { searchBranches(pagination: { page: 0, size: 0 }) { branches { name } } }"
  }'
```

#### **Output:**
```json
{
  "errors": [
    {
      "message": "Page number must be greater than 0",
      "locations": [
        {
          "line": 1,
          "column": 9
        }
      ],
      "path": [
        "searchBranches"
      ],
      "extensions": {
        "classification": "ValidationError"
      }
    }
  ],
  "data": {
    "searchBranches": null
  }
}
```

---

## 🧪 **9. Test Data Setup**

Để test các ví dụ trên, hãy thêm dữ liệu mẫu vào MongoDB:

```javascript
// Kết nối MongoDB và thêm dữ liệu test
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

## 🎯 **10. GraphiQL Testing**

### **Truy cập GraphiQL:**
1. Mở trình duyệt: `http://localhost:8080/graphiql`
2. Endpoint URL: `http://localhost:8080/api/v1/graphql`
3. Paste các query examples vào editor
4. Click "Play" để execute

### **GraphiQL Interface:**
- **Query Editor**: Nhập GraphQL queries
- **Variables**: Nhập variables nếu có
- **Response**: Xem kết quả
- **Documentation**: Xem schema documentation

---

## 📊 **11. Performance Examples**

### **Dynamic Projection Test**

#### **Query chỉ 2 fields:**
```graphql
query {
  branchInfo(id: "b1") {
    name
    manager
  }
}
```

#### **Query tất cả fields:**
```graphql
query {
  branchInfo(id: "b1") {
    id
    name
    address
    phone
    manager
    region
  }
}
```

**Kết quả:** MongoDB chỉ fetch các fields được request, tối ưu performance và bandwidth.

---

## 🔧 **12. Advanced Usage**

### **Variables trong Query**

#### **Input:**
```bash
curl -X POST http://localhost:8080/api/v1/graphql \
  -H "Content-Type: application/json" \
  -d '{
    "query": "query GetBranch($id: ID!) { branchInfo(id: $id) { name manager } }",
    "variables": { "id": "b1" }
  }'
```

#### **Output:**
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

### **Operation Name**

#### **Input:**
```bash
curl -X POST http://localhost:8080/api/v1/graphql \
  -H "Content-Type: application/json" \
  -d '{
    "query": "query GetBranch { branchInfo(id: \"b1\") { name } } query SearchBranches { searchBranches { branches { name } } }",
    "operationName": "GetBranch"
  }'
```

#### **Output:**
```json
{
  "data": {
    "branchInfo": {
      "name": "Chi nhánh Hà Nội"
    }
  }
}
```

---

## 🎯 **Summary**

- ✅ **Default Endpoint**: `/api/v1/graphql`
- ✅ **Method**: `POST`
- ✅ **Content-Type**: `application/json`
- ✅ **Dynamic Projection**: Chỉ fetch fields được request
- ✅ **Error Handling**: Structured error responses
- ✅ **Pagination**: Full pagination support
- ✅ **Filtering**: Multiple filter options
- ✅ **Sorting**: Flexible sorting
- ✅ **Variables**: Support GraphQL variables
- ✅ **Operation Names**: Support multiple operations
