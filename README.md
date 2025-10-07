# Spring Boot GraphQL with MongoDB

Dự án Spring Boot GraphQL với MongoDB, hỗ trợ dynamic projection để chỉ truy vấn các trường được yêu cầu bởi client.

## 🚀 Tech Stack

- **Spring Boot 3.4.6**
- **Java 21**
- **MongoDB**
- **Spring GraphQL**
- **Lombok**
- **Spring Data MongoDB**

## 📋 Yêu cầu hệ thống

- Java 21+
- Maven 3.6+
- MongoDB 4.4+

## 🛠️ Cài đặt và chạy

### 1. Clone repository
```bash
git clone <repository-url>
cd spring-graphql-mongodb
```

### 2. Cài đặt MongoDB
Đảm bảo MongoDB đang chạy trên localhost:27017

### 3. Chạy ứng dụng
```bash
mvn spring-boot:run
```

### 4. Truy cập GraphiQL
Mở trình duyệt và truy cập: http://localhost:8080/graphiql

## 📊 Cấu trúc dữ liệu

### Collection: branch
```json
{
  "_id": "b1",
  "name": "Chi nhánh Hà Nội",
  "address": "123 Đường ABC, Quận 1, Hà Nội",
  "phone": "024-1234-5678",
  "manager": "Nguyễn Văn A",
  "region": "Miền Bắc"
}
```

## 🔍 GraphQL Queries

### 1. Query cơ bản theo ID
```graphql
query {
  branchInfo(id: "b1") {
    name
    manager
  }
}
```

### 2. Query với tất cả trường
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

### 3. Query chỉ một trường
```graphql
query {
  branchInfo(id: "b1") {
    name
  }
}
```

### 4. Search branches với filter
```graphql
query {
  searchBranches(
    filter: {
      region: "Miền Bắc"
      nameContains: "Hà Nội"
    }
    pagination: {
      page: 1
      size: 10
    }
    sort: {
      field: "name"
      direction: ASC
    }
  ) {
    branches {
      id
      name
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

### 5. Search với exact match
```graphql
query {
  searchBranches(
    filter: {
      manager: "Nguyễn Văn A"
      region: "Miền Bắc"
    }
  ) {
    branches {
      name
      address
      phone
    }
    totalCount
  }
}
```

### 6. Search với partial match (case-insensitive)
```graphql
query {
  searchBranches(
    filter: {
      addressContains: "Quận 1"
      managerContains: "Nguyễn"
    }
  ) {
    branches {
      name
      address
      manager
    }
  }
}
```

## 🏗️ Kiến trúc dự án

```
src/main/java/com/example/springgraphqlmongodb/
├── model/
│   ├── Branch.java                 # Entity model
│   ├── dto/                        # Data Transfer Objects
│   │   ├── BranchFilter.java       # Filter conditions
│   │   ├── PaginationInput.java    # Pagination parameters
│   │   ├── SortInput.java          # Sort parameters
│   │   └── BranchSearchResult.java # Search result
│   └── error/                      # Error models
│       ├── ValidationError.java    # Validation errors
│       ├── NotFoundError.java      # Not found errors
│       └── DatabaseError.java      # Database errors
├── repository/
│   └── BranchRepository.java       # Data access layer
├── service/
│   └── BranchService.java          # Business logic layer
├── graphql/
│   └── BranchResolver.java         # GraphQL resolver
├── exception/
│   └── GraphQLExceptionHandler.java # Global error handler
├── util/
│   └── GraphQLFieldExtractor.java  # Utility for field extraction
└── SpringGraphqlMongodbApplication.java
```

## ⚡ Tính năng chính

### 🔍 Dynamic Projection
- Tự động phát hiện các trường được yêu cầu trong GraphQL query
- Chỉ truy vấn các trường cần thiết từ MongoDB
- Tối ưu hóa hiệu suất và băng thông

### 🔎 Advanced Search
- **Multiple Filter Conditions**: Hỗ trợ filter theo nhiều điều kiện
- **Exact Match**: Tìm kiếm chính xác theo giá trị
- **Partial Match**: Tìm kiếm gần đúng với regex (case-insensitive)
- **Pagination**: Phân trang với page, size, totalCount
- **Sorting**: Sắp xếp theo nhiều trường khác nhau

### 🛡️ Error Handling
- **Input Validation**: Kiểm tra tính hợp lệ của input
- **Global Exception Handler**: Xử lý lỗi toàn cục cho GraphQL
- **Detailed Error Messages**: Thông báo lỗi chi tiết và rõ ràng
- **Database Error Handling**: Xử lý lỗi từ MongoDB

### 🏗️ Architecture
- **Read-Only API**: Tối ưu cho read operations
- **Domain-Driven Design**: Clean architecture với DDD patterns
- **Repository Pattern**: Data access layer với MongoDB
- **DTO Pattern**: Data Transfer Objects cho input/output
- **Clean Code**: Code được tổ chức rõ ràng, dễ maintain

## 🧪 Test Data

Để test ứng dụng, bạn có thể thêm dữ liệu mẫu vào MongoDB:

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
  }
]);
```

## 🔧 Cấu hình

### application.properties
```properties
# MongoDB Configuration
spring.data.mongodb.host=localhost
spring.data.mongodb.port=27017
spring.data.mongodb.database=branchdb

# GraphQL Configuration
spring.graphql.graphiql.enabled=true
spring.graphql.graphiql.path=/graphiql

# Server Configuration
server.port=8080
```

## 📝 API Endpoints

- **GraphQL Endpoint**: http://localhost:8080/api/v1/graphql
- **GraphiQL Interface**: http://localhost:8080/graphiql

## 🎯 Ví dụ sử dụng

### 1. Query với 2 trường
```graphql
query {
  branchInfo(id: "b1") {
    name
    manager
  }
}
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

### 2. Query với tất cả trường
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

**Response:**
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

## 🚨 Lưu ý

- Ứng dụng tự động phát hiện các trường được yêu cầu trong GraphQL query
- MongoDB projection được xây dựng động dựa trên selection set
- Luôn bao gồm trường `_id` trong projection
- Logging được bật để theo dõi quá trình xử lý

## 🤝 Đóng góp

1. Fork dự án
2. Tạo feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to branch (`git push origin feature/AmazingFeature`)
5. Mở Pull Request
