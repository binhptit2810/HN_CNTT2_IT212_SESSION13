# NHẬT KÝ YÊU CẦU (PROMPT LOG) - DỰ ÁN SMART E-SHOP
Tài liệu ghi lại toàn bộ các câu hỏi và yêu cầu (prompts) từ phía người dùng đã sử dụng để hoàn thiện hệ thống Backend.

---

### Prompt 1: Viết tài liệu SRS (Software Requirement Specification)
> Bạn là Senior System Analyst.
> 
> Dựa trên toàn bộ kết quả phân tích trước đó.
> 
> Hãy viết tài liệu Software Requirement Specification theo chuẩn IEEE.
> 
> Bao gồm:
> 
> 1. Introduction
> 
> 1.1 Purpose
> 
> 1.2 Scope
> 
> 1.3 Definitions
> 
> 2. Overall Description
> 
> 2.1 Product Perspective
> 
> 2.2 Product Functions
> 
> 2.3 User Classes
> 
> 2.4 Constraints
> 
> 3. Functional Requirements
> 
> 4. Non Functional Requirements
> 
> 5. Database Design
> 
> 6. Security Requirements
> 
> 7. Performance Requirements
> 
> 8. Future Enhancement
> 
> 9. Conclusion
> 
> Viết bằng Markdown.
> 
> Trình bày chuyên nghiệp.
> 
> Không viết sơ sài.

---

### Prompt 2: Thiết kế các JPA Entity
> Bạn là Senior Java Backend Developer.
> 
> Dựa trên ERD.
> 
> Sinh các Entity JPA:
> 
> User
> 
> Role
> 
> Product
> 
> Order
> 
> OrderItem
> 
> Yêu cầu:
> 
> Spring Boot 3
> 
> Java 21
> 
> Hibernate
> 
> Jakarta Validation
> 
> Lombok
> 
> Sử dụng
> 
> @OneToMany
> 
> @ManyToOne
> 
> @ManyToMany
> 
> FetchType.LAZY
> 
> Cascade phù hợp
> 
> Không dùng FetchType.EAGER.
> 
> Thêm đầy đủ annotation.
> 
> Có JavaDoc.

---

### Prompt 3: Giải quyết lỗi N+1 Query
> Bạn là Java Performance Expert.
> 
> Thiết kế Repository để giải quyết triệt để bài toán N+1 Query.
> 
> Yêu cầu:
> 
> Sử dụng:
> 
> @EntityGraph
> 
> FetchType.LAZY
> 
> JPQL nếu cần
> 
> Không sử dụng FetchType.EAGER.
> 
> Giải thích:
> 
> - Tại sao xảy ra N+1
> - Vì sao EntityGraph giải quyết được
> - Cho ví dụ Repository đầy đủ.

---

### Prompt 4: Sinh các DTO (Data Transfer Objects)
> Sinh DTO cho toàn bộ Entity.
> 
> Bao gồm:
> 
> Create DTO
> 
> Update DTO
> 
> Response DTO
> 
> Không trả password.
> 
> Có Validation.
> 
> Có JavaDoc.

---

### Prompt 5: Sinh các Repository JPA
> Sinh Repository cho toàn bộ Entity.
> 
> Kế thừa JpaRepository.
> 
> Có EntityGraph tại các vị trí cần thiết.
> 
> Có các phương thức tìm kiếm hợp lý.
> 
> Có comment JavaDoc.

---

### Prompt 6: Sinh các Services & Business Logic
> Sinh tầng Service.
> 
> Bao gồm:
> 
> Interface
> 
> Implementation
> 
> Business Logic
> 
> Validation
> 
> DTO Mapping
> 
> Không viết logic trong Controller.

---

### Prompt 7: Sinh các REST Controllers
> Sinh REST Controller.
> 
> Theo chuẩn RESTful API.
> 
> Có:
> 
> GET
> 
> POST
> 
> PUT
> 
> DELETE
> 
> Trả về ResponseEntity.
> 
> Có Swagger Annotation.
> 
> Có JavaDoc.

---

### Prompt 8: Cấu hình Spring Security 6 & JWT
> Bạn là chuyên gia Spring Security.
> 
> Sinh toàn bộ cấu hình Spring Security 6.
> 
> Bao gồm:
> 
> SecurityFilterChain
> 
> PasswordEncoder
> 
> AuthenticationManager
> 
> JwtAuthenticationFilter
> 
> JwtService
> 
> AuthenticationProvider
> 
> AuthenticationEntryPoint
> 
> AccessDeniedHandler
> 
> JWT Expiration
> 
> Refresh Token nếu cần.
> 
> Code đầy đủ.

---

### Prompt 9: Cấu hình Phân quyền RBAC
> Cấu hình RBAC.
> 
> API:
> 
> /api/v1/public/**
> 
> Cho phép tất cả.
> 
> ------------------------------------------------
> 
> /api/v1/admin/products/**
> 
> STAFF
> 
> MANAGER
> 
> ------------------------------------------------
> 
> /api/v1/admin/users/**
> 
> MANAGER
> 
> ------------------------------------------------
> 
> Sử dụng Spring Security 6.
> 
> Sinh SecurityFilterChain hoàn chỉnh.

---

### Prompt 10: Sinh Global Exception Handler
> Sinh Global Exception Handler.
> 
> Yêu cầu:
> 
> Validation Error
> 
> Not Found
> 
> Business Exception
> 
> 401 Unauthorized
> 
> 403 Forbidden
> 
> 500 Internal Error
> 
> Trả JSON.
> 
> Có timestamp.
> 
> Có path.
> 
> Có message.
> 
> Có status.

---

### Prompt 11: Sinh cấu hình ứng dụng
> Sinh file application.properties.
> 
> Bao gồm:
> 
> MySQL
> 
> JPA
> 
> Hibernate
> 
> JWT Secret
> 
> JWT Expiration
> 
> Server Port
> 
> Logging
> 
> Encoding UTF-8

---

### Prompt 12: Đánh giá Kiến trúc và Refactor Hệ thống
> Bạn là Senior Software Architect.
> 
> Hãy kiểm tra toàn bộ hệ thống Smart E-Shop.
> 
> Kiểm tra:
> 
> - Clean Architecture
> - SOLID
> - MVC
> - DTO
> - Validation
> - Security
> - JWT
> - N+1 Query
> - Entity Relationship
> - REST API
> - Naming Convention
> - Clean Code
> 
> Nếu phát hiện lỗi hãy sửa lại và giải thích.
> 
> Đưa ra danh sách các điểm cần cải thiện trước khi triển khai thực tế.

---
