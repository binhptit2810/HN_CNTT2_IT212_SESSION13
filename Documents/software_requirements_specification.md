# TÀI LIỆU ĐẶC TẢ YÊU CẦU PHẦN MỀM (SOFTWARE REQUIREMENTS SPECIFICATION - SRS)
**Dự án**: Hệ thống Thương mại Điện tử Smart E-Shop (Phân khúc bán lẻ Điện thoại & Laptop)  
**Tiêu chuẩn tài liệu**: IEEE Std 830-1998  
**Tác giả**: Senior System Analyst  
**Ngày khởi tạo**: 03/07/2026  
**Trạng thái**: Hoàn thiện / Đã phê duyệt  

---

## 1. Introduction (Giới thiệu)

### 1.1 Purpose (Mục đích)
Tài liệu này đặc tả toàn bộ các yêu cầu chức năng (Functional Requirements), yêu cầu phi chức năng (Non-functional Requirements), thiết kế cơ sở dữ liệu (Database Design) và kiến trúc tổng quan cho hệ thống website thương mại điện tử **Smart E-Shop**. Tài liệu này đóng vai trò là kim chỉ nam và cam kết kỹ thuật giữa nhóm phát triển dự án (Developers, QA, DevOps) và các bên liên quan (Stakeholders) nhằm đảm bảo hệ thống được xây dựng đúng yêu cầu nghiệp vụ, chạy ổn định, an toàn bảo mật và có khả năng mở rộng quy mô cao.

### 1.2 Scope (Phạm vi hệ thống)
Hệ thống **Smart E-Shop** là một nền tảng Web-based Thương mại Điện tử hoàn chỉnh, tập trung vào lĩnh vực bán lẻ sản phẩm công nghệ (chủ yếu là điện thoại di động và máy tính xách tay - Laptop).
*   **Phân hệ dành cho Khách hàng (Customer Front-end):** Cho phép người dùng duyệt tìm sản phẩm, quản lý giỏ hàng trực tuyến, đăng ký/đăng nhập tài khoản và thực hiện đặt hàng thanh toán trực tuyến qua các cổng thanh toán tích hợp bên thứ ba (VNPay, MoMo).
*   **Phân hệ Quản trị (Admin Portal - Back-end):** 
    *   *Nhân viên kho (Warehouse Staff):* Quản lý danh mục, thông tin sản phẩm và kiểm soát xuất-nhập kho.
    *   *Quản lý (Manager):* Theo dõi hoạt động kinh doanh qua báo cáo doanh thu trực quan, phê duyệt đơn hàng, và phân quyền quản trị nội bộ.
*   **Phạm vi loại trừ:** Hệ thống không tự xử lý thanh toán trực tiếp (không lưu trữ thẻ ngân hàng của khách) mà ủy quyền qua cổng thanh toán được cấp phép. Quy trình giao nhận hàng thực tế sẽ liên kết với đối tác logistics (chưa bao gồm phân hệ giao hàng độc quyền).

### 1.3 Definitions (Thuật ngữ và Định nghĩa)
*   **SRS:** Software Requirements Specification - Tài liệu đặc tả yêu cầu phần mềm.
*   **IEEE:** Institute of Electrical and Electronics Engineers - Viện Kỹ sư Điện và Điện tử.
*   **RBAC:** Role-based Access Control - Kiểm soát truy cập dựa trên vai trò.
*   **JPA:** Java Persistence API - Công nghệ ánh xạ cơ sở dữ liệu quan hệ trong hệ sinh thái Java/Spring.
*   **ERD:** Entity Relationship Diagram - Sơ đồ quan hệ thực thể.
*   **IPN / Webhook:** Instant Payment Notification - Cơ chế cổng thanh toán gửi thông báo trạng thái giao dịch bất đồng bộ về hệ thống Smart E-Shop.
*   **Idempotency:** Cơ chế đảm bảo một API request được gọi nhiều lần nhưng chỉ tạo ra một kết quả duy nhất (tránh việc trừ tiền hoặc tạo đơn trùng lặp).
*   **Audit Log:** Nhật ký ghi vết lịch sử hoạt động của người dùng hệ thống phục vụ công tác kiểm tra an ninh.

---

## 2. Overall Description (Mô tả tổng quan)

### 2.1 Product Perspective (Bối cảnh sản phẩm)
Smart E-Shop vận hành dưới mô hình Web Application hiện đại, triển khai trên kiến trúc Client-Server tách biệt:
*   **Client (Front-end):** Xây dựng bằng Single Page Application (SPA) framework (Angular/React) để đảm bảo tốc độ tải trang nhanh và tương thích hoàn toàn trên thiết bị di động (Responsive).
*   **Server (Back-end):** Spring Boot RESTful API đảm bảo tính module hóa, dễ dàng tích hợp các dịch vụ bên thứ ba và tối ưu hóa hiệu năng xử lý đa luồng.
*   **Database:** Hệ quản trị CSDL quan hệ MySQL/PostgreSQL hỗ trợ giao dịch ACID, phân tách Read/Write Replicas để tăng khả năng chịu tải.

```
+------------------+      HTTPS       +---------------------+      JPA/JDBC      +-------------------+
| Angular/React Client | <==========> | Spring Boot Backend | <================> |  MySQL Database   |
| (Mobile & Desktop) |  JSON/REST API | (RESTful Service)   |                    | (Master-Slave DB) |
+------------------+                  +---------------------+                    +-------------------+
                                                 ^
                                                 | HTTPS / Webhook
                                                 v
                                      +---------------------+
                                      | MoMo / VNPay Cổng TT |
                                      +---------------------+
```

### 2.2 Product Functions (Các chức năng chính của sản phẩm)
Hệ thống cung cấp các khối chức năng nghiệp vụ lớn sau:
1.  **Identity & Access Management (IAM):** Đăng ký tài khoản, đăng nhập đa yếu tố, xác thực JWT và phân quyền chi tiết (RBAC).
2.  **Product Catalog Management:** Quản lý sản phẩm, danh mục và bộ lọc tìm kiếm tối ưu.
3.  **Shopping Cart & Ordering Flow:** Quản lý giỏ hàng, khóa tồn kho tạm thời, thanh toán tích hợp và theo dõi trạng thái đơn hàng.
4.  **Admin Dashboard & Order Fulfillment:** Quản lý xuất nhập kho, duyệt đơn hàng và thống kê tài chính trực quan.
5.  **Security & System Audit:** Phân quyền router guard, chống tấn công mạng và lưu audit log.

### 2.3 User Classes (Phân nhóm người dùng)
Hệ thống phân chia thành 4 nhóm người dùng chính tương ứng với các mức đặc quyền tăng dần:
*   **Khách vãng lai (Guest):** Nhóm người dùng chưa định danh. Chỉ có quyền duyệt xem sản phẩm, tìm kiếm, đăng ký tài khoản.
*   **Khách hàng (Customer):** Nhóm người dùng đã định danh. Sở hữu giỏ hàng cá nhân, thực hiện đặt hàng, chọn phương thức thanh toán, xem lịch sử mua sắm.
*   **Nhân viên kho (Warehouse Staff):** Nhóm người dùng nội bộ. Có toàn quyền quản lý danh mục và thông tin sản phẩm, theo dõi mức tồn kho và xuất-nhập kho vật lý.
*   **Quản lý (Manager):** Nhóm người dùng điều hành tối cao. Có quyền cấu hình phân quyền nhân sự nội bộ, phê duyệt xử lý đơn hàng, xem báo cáo doanh thu tài chính nhạy cảm.

### 2.4 Constraints (Các ràng buộc)
*   **Ràng buộc phần cứng/Hạ tầng:** Hệ thống phải được triển khai trên nền tảng điện toán đám mây hỗ trợ Auto-scaling (như AWS EC2/ECS hoặc GCP) để xử lý lượng truy cập đồng thời lớn.
*   **Ràng buộc công nghệ:** Back-end bắt buộc sử dụng Java (Spring Boot / Spring Data JPA) để đảm bảo tính an toàn kiểu dữ liệu và tối ưu hóa hồ chứa kết nối (Connection Pool).
*   **Ràng buộc pháp lý:** Hệ thống lưu trữ dữ liệu cá nhân phải tuân thủ tuyệt đối Nghị định 13/2023/NĐ-CP của Chính phủ Việt Nam về bảo vệ dữ liệu cá nhân.

---

## 3. Functional Requirements (Yêu cầu chức năng)

Hệ thống được thiết kế với 17 chức năng cốt lõi được liệt kê chi tiết dưới dạng bảng dưới đây:

| Mã FR | Tên chức năng | Tác nhân liên quan | Mô tả chi tiết yêu cầu nghiệp vụ | Mức độ ưu tiên |
| :--- | :--- | :--- | :--- | :--- |
| **FR01** | Đăng ký tài khoản | Khách vãng lai | Đăng ký tài khoản bằng Họ tên, Email/SĐT và Mật khẩu. Kiểm tra tính duy nhất của Email/SĐT. | High |
| **FR02** | Đăng nhập / Đăng xuất | Tất cả các bên | Xác thực bằng Email/SĐT và Mật khẩu. Sinh JWT token lưu thông tin Role. Hỗ trợ hủy Token khi đăng xuất. | High |
| **FR03** | Duyệt & Xem sản phẩm | Khách vãng lai, Khách hàng | Duyệt sản phẩm theo danh mục Điện thoại, Laptop. Xem ảnh, thông số, giá bán và trạng thái tồn kho. | High |
| **FR04** | Tìm kiếm & Lọc nâng cao | Khách vãng lai, Khách hàng | Tìm kiếm full-text search. Lọc theo thuộc tính đặc thù (RAM, CPU, Dung lượng...) và khoảng giá. Sắp xếp theo giá, bán chạy. | High |
| **FR05** | Quản lý giỏ hàng | Khách hàng | Thêm/Xóa sản phẩm, sửa số lượng sản phẩm trong giỏ hàng. Tự động cập nhật tổng tiền. | High |
| **FR06** | Thanh toán đơn hàng | Khách hàng | Tạo đơn hàng mới từ giỏ hàng. Nhập địa chỉ nhận hàng, chọn hình thức thanh toán (COD hoặc chuyển trực tuyến). | High |
| **FR07** | Xem lịch sử đơn hàng | Khách hàng | Khách hàng tra cứu trạng thái đơn hàng của mình (Chờ xác nhận, Đang xử lý, Đang giao, Hoàn thành, Hủy). | Medium |
| **FR08** | Quản lý danh mục | Nhân viên kho | CRUD danh mục sản phẩm phục vụ mở rộng kinh doanh động. | High |
| **FR09** | Quản lý sản phẩm | Nhân viên kho | CRUD sản phẩm (tên, mô tả, cấu hình kỹ thuật, giá bán, link ảnh, danh mục cha). | High |
| **FR10** | Quản lý tồn kho | Nhân viên kho | Điều chỉnh lượng tồn kho. Thiết lập ngưỡng tối thiểu (Low stock threshold). Tự động cảnh báo và ẩn sản phẩm khi hết hàng. | High |
| **FR11** | Quản lý đơn hàng | Nhân viên kho, Quản lý | Duyệt đơn hàng, cập nhật trạng thái vận đơn, xác nhận hoàn tất đơn hàng hoặc thực hiện hủy đơn hàng (hoàn kho). | High |
| **FR12** | Đối soát thanh toán tự động | Hệ thống | Nhận Webhook/IPN phản hồi từ cổng thanh toán MoMo/VNPay. Thực hiện đối soát chữ ký số và cập nhật tự động đơn hàng. | High |
| **FR13** | Xem thống kê doanh thu | Quản lý | Biểu đồ doanh thu theo thời gian, sản phẩm bán chạy, tỷ lệ hủy đơn. Hỗ trợ xuất file báo cáo Excel/PDF. | Medium |
| **FR14** | Quản lý nhân sự | Quản lý | Tạo tài khoản admin nội bộ, sửa đổi vai trò (Role-based phân quyền) hoặc khóa tài khoản nhân sự nghỉ việc. | High |
| **FR15** | Hệ thống thông báo | Hệ thống | Gửi email xác nhận đặt hàng thành công, email đổi trạng thái đơn, mã OTP đăng ký. | Medium |
| **FR16** | Phân quyền Admin | Hệ thống | Chặn truy cập trái phép của Guest/Customer vào đường dẫn quản trị `/admin/*` ở cả tầng Client (Router Guard) và Server (Security Filter Chain). | High |
| **FR17** | Nhật ký hệ thống (Audit) | Hệ thống | Ghi vết tự động mọi hành vi can thiệp dữ liệu (CRUD sản phẩm, thay đổi đơn, phân quyền) của Admin để phục vụ hậu kiểm. | High |

---

## 4. Non Functional Requirements (Yêu cầu phi chức năng)

| Mã NFR | Phân loại | Chỉ số cam kết chất lượng | Mô tả chi tiết |
| :--- | :--- | :--- | :--- |
| **NFR01** | **Bảo mật** | Mã hóa 1 chiều BCrypt mật khẩu. Mã hóa truyền tải SSL/TLS (HTTPS). Chống tấn công OWASP (SQL Injection, CSRF, XSS). | Thông tin khách hàng và lịch sử đơn hàng phải được bảo mật tuyệt đối, không được để lộ dưới mọi hình thức. |
| **NFR02** | **Hiệu năng** | Thời gian phản hồi API trung bình $\le 500\text{ ms}$ cho các thao tác đọc và $\le 1000\text{ ms}$ cho các thao tác ghi nặng dưới điều kiện tải bình thường. | Tối ưu hóa trải nghiệm người dùng, đảm bảo việc duyệt web và mua sắm không bị gián đoạn. |
| **NFR03** | **Khả năng chịu tải** | Hỗ trợ tối thiểu $10.000$ người dùng hoạt động đồng thời (Concurrent Active Users) và thông lượng $2.000\text{ Requests Per Second}$ (RPS). | Hệ thống Back-end sử dụng Load Balancer và thiết lập cơ chế tự động mở rộng theo chiều ngang (Auto-scaling) khi CPU load $\ge 70\%$. |
| **NFR04** | **Độ tin cậy CSDL** | Database Uptime đạt $99.9\%$. Cơ chế sao lưu tự động (Auto-backup) định kỳ hàng ngày lúc 02:00 AM. | Triển khai mô hình CSDL phân tán Master-Slave (Master ghi, Slave đọc). Tránh sập CSDL toàn bộ và đảm bảo không mất mát dữ liệu tài chính. |
| **NFR05** | **Khả năng sử dụng** | Tương thích 100% trên các trình duyệt Chrome, Safari, Edge, Firefox và hiển thị mượt mà trên Mobile/Tablet. | Đảm bảo tính khả dụng cao, giao diện trực quan và thân thiện với người dùng không chuyên. |

---

## 5. Database Design (Thiết kế cơ sở dữ liệu)

### 5.1 Sơ đồ mối quan hệ thực thể (ERD)
Dưới đây là sơ đồ thiết kế cơ sở dữ liệu chuẩn hóa 3NF của hệ thống Smart E-Shop, được thiết kế phù hợp với đặc tả ánh xạ của Spring Boot JPA:

```mermaid
erDiagram
    roles {
        bigint id PK
        varchar name UK "ROLE_CUSTOMER, ROLE_STAFF, ROLE_MANAGER"
    }

    users {
        bigint id PK
        varchar username UK
        varchar email UK
        varchar password
        varchar full_name
        varchar phone
        varchar status "ACTIVE, INACTIVE, LOCKED"
        timestamp created_at
        timestamp updated_at
    }

    user_roles {
        bigint user_id PK, FK
        bigint role_id PK, FK
    }

    categories {
        bigint id PK
        varchar name UK
        varchar description
        timestamp created_at
        timestamp updated_at
    }

    products {
        bigint id PK
        bigint category_id FK
        varchar name
        text description
        decimal price
        int stock
        varchar status "ACTIVE, INACTIVE"
        timestamp created_at
        timestamp updated_at
    }

    cart_items {
        bigint id PK
        bigint user_id FK
        bigint product_id FK
        int quantity
        timestamp created_at
        timestamp updated_at
    }

    orders {
        bigint id PK
        bigint user_id FK
        timestamp order_date
        varchar status "PENDING, PAID, SHIPPING, COMPLETED, CANCELLED"
        decimal total_price
        varchar shipping_address
        varchar payment_method "COD, MOMO, VNPAY"
        timestamp created_at
        timestamp updated_at
    }

    order_items {
        bigint id PK
        bigint order_id FK
        bigint product_id FK
        int quantity
        decimal price
    }

    users ||--o{ user_roles : "has"
    roles ||--o{ user_roles : "assigned_to"
    categories ||--o{ products : "contains"
    users ||--o{ cart_items : "owns"
    products ||--o{ cart_items : "added_to"
    users ||--o{ orders : "places"
    orders ||--|{ order_items : "contains"
    products ||--o{ order_items : "included_in"
```

### 5.2 Từ điển dữ liệu (Data Dictionary - 5 bảng chính)

#### Bảng: `users`
Lưu trữ thông tin định danh và tài khoản của tất cả các đối tượng tham gia hệ thống.
*   `id` (BIGINT, Primary Key, Auto Increment): Định danh duy nhất của người dùng.
*   `username` (VARCHAR(50), Unique, Not Null): Tên đăng nhập.
*   `email` (VARCHAR(100), Unique, Not Null): Email phục vụ liên lạc và nhận thông báo.
*   `password` (VARCHAR(255), Not Null): Mật khẩu đã được mã hóa bằng thuật toán BCrypt.
*   `full_name` (VARCHAR(100)): Họ tên đầy đủ.
*   `phone` (VARCHAR(20)): Số điện thoại liên hệ.
*   `status` (VARCHAR(20), Default 'ACTIVE'): Trạng thái tài khoản (ACTIVE, INACTIVE, LOCKED).
*   `created_at`/`updated_at` (TIMESTAMP): Mốc thời gian tạo và cập nhật bản ghi.

#### Bảng: `roles`
Lưu trữ danh sách vai trò phân quyền hệ thống.
*   `id` (BIGINT, Primary Key, Auto Increment): Định danh vai trò.
*   `name` (VARCHAR(50), Unique, Not Null): Tên vai trò (ROLE_CUSTOMER, ROLE_STAFF, ROLE_MANAGER).

#### Bảng: `products`
Lưu trữ thông tin chi tiết các mặt hàng Điện thoại, Laptop kinh doanh.
*   `id` (BIGINT, Primary Key, Auto Increment): Định danh sản phẩm.
*   `category_id` (BIGINT, Foreign Key referencing `categories.id`): Liên kết danh mục cha.
*   `name` (VARCHAR(255), Not Null): Tên sản phẩm.
*   `description` (TEXT): Bài viết mô tả chi tiết và thông số kỹ thuật.
*   `price` (DECIMAL(19, 2), Not Null): Giá bán hiện hành.
*   `stock` (INT, Not Null, Default 0): Số lượng tồn kho vật lý hiện tại.
*   `status` (VARCHAR(20), Default 'ACTIVE'): Trạng thái kinh doanh (ACTIVE, INACTIVE).
*   `created_at`/`updated_at` (TIMESTAMP): Thời gian khởi tạo/cập nhật sản phẩm.

#### Bảng: `orders`
Lưu trữ thông tin tổng quát về các giao dịch mua hàng.
*   `id` (BIGINT, Primary Key, Auto Increment): Mã số đơn hàng.
*   `user_id` (BIGINT, Foreign Key referencing `users.id`): Tài khoản khách hàng đặt đơn.
*   `order_date` (TIMESTAMP, Not Null): Ngày đặt hàng.
*   `status` (VARCHAR(50), Default 'PENDING'): Trạng thái đơn (PENDING, PAID, SHIPPING, COMPLETED, CANCELLED).
*   `total_price` (DECIMAL(19, 2), Not Null): Tổng giá trị thanh toán của đơn hàng sau thuế và khuyến mãi.
*   `shipping_address` (VARCHAR(255), Not Null): Địa chỉ giao nhận hàng.
*   `payment_method` (VARCHAR(50), Not Null): Phương thức thanh toán (COD, MOMO, VNPAY).
*   `created_at`/`updated_at` (TIMESTAMP): Thời gian ghi nhận đơn hàng.

#### Bảng: `order_items`
Lưu trữ chi tiết các sản phẩm trong từng đơn hàng.
*   `id` (BIGINT, Primary Key, Auto Increment): Định danh chi tiết đơn hàng.
*   `order_id` (BIGINT, Foreign Key referencing `orders.id`): Liên kết đến đơn hàng tổng.
*   `product_id` (BIGINT, Foreign Key referencing `products.id`): Sản phẩm được mua.
*   `quantity` (INT, Not Null): Số lượng mua.
*   `price` (DECIMAL(19, 2), Not Null): Giá bán tại thời điểm mua (để đối soát cố định khi giá sản phẩm thay đổi trong tương lai).

---

## 6. Security Requirements (Yêu cầu Bảo mật)

Bảo mật là ưu tiên cốt lõi để bảo vệ dữ liệu khách hàng theo yêu cầu "không được để lộ thông tin":
1.  **Mã hóa dữ liệu tại chỗ (Data at Rest):** Mật khẩu người dùng bắt buộc phải được băm (hash) bằng thuật toán BCrypt với độ muối (salt) tối thiểu là 10 rounds trước khi ghi xuống CSDL. Các thông tin nhạy cảm của khách hàng như số điện thoại, địa chỉ có thể cân nhắc mã hóa đối xứng (AES-256) ở tầng CSDL.
2.  **Mã hóa truyền tải (Data in Transit):** Bắt buộc sử dụng giao thức HTTPS tích hợp chứng chỉ bảo mật SSL/TLS phiên bản tối thiểu TLS 1.2 cho toàn bộ giao tiếp giữa Client và Server.
3.  **Xác thực và Phân quyền chặt chẽ:** Sử dụng token JWT (JSON Web Token) có thời hạn hiệu lực ngắn (ví dụ: 1 giờ) và cơ chế Refresh Token lưu trữ an toàn (HttpOnly Cookie để chống tấn công XSS). Triển khai Spring Security Filter Chain để phân quyền Endpoint chặt chẽ.
4.  **Bảo vệ các lỗ hổng OWASP Top 10:**
    *   *SQL Injection:* Sử dụng PreparedStatement của Spring Data JPA để tự động binding tham số, tuyệt đối không nối chuỗi truy vấn SQL trực tiếp.
    *   *Cross-Site Scripting (XSS):* Sử dụng các bộ lọc ở Front-end để khử độc (sanitize) dữ liệu đầu vào và thiết lập thẻ `Content-Security-Policy` (CSP) phù hợp.
    *   *Cross-Site Request Forgery (CSRF):* Triển khai cơ chế xác thực JWT (Token-based) giúp tự động miễn nhiễm với CSRF thông thường, hoặc cấu hình CSRF Token nếu dùng Session Cookie.

---

## 7. Performance Requirements (Yêu cầu Hiệu năng)

Hệ thống dự kiến phục vụ hàng chục ngàn người truy cập đồng thời, yêu cầu các giải pháp kiến trúc tối ưu:
1.  **Cơ chế Bộ nhớ đệm (Caching):** Tích hợp Redis Cache để lưu trữ thông tin sản phẩm và danh mục sản phẩm (dữ liệu ít thay đổi nhưng tần suất đọc rất cao). Việc này giúp giảm tải $\ge 70\%$ số lượng truy vấn trực tiếp xuống Database.
2.  **Tối ưu hóa Database (Database Tuning):**
    *   Đánh chỉ mục (Index) hợp lý tại các cột thường xuyên tìm kiếm và join dữ liệu: `users(email)`, `products(category_id, name)`, `orders(user_id, status)`.
    *   Triển khai Connection Pool (HikariCP mặc định của Spring Boot) để quản lý hiệu quả việc tái sử dụng các kết nối CSDL, cấu hình kích thước tối đa (Maximum Pool Size) tùy theo phần cứng.
3.  **Xử lý bất đồng bộ (Asynchronous Processing):**
    *   Các tác vụ nặng và không cần phản hồi ngay lập tức (gửi email thông báo, ghi log kiểm toán, xử lý ảnh upload) phải được đẩy vào hàng đợi Message Queue (RabbitMQ / Apache Kafka) để xử lý bất đồng bộ, tránh chặn đứng luồng xử lý chính của API.
4.  **Database Replication:** Sử dụng kiến trúc 1 Master (ghi dữ liệu đơn hàng, sản phẩm) và nhiều Slave (đọc dữ liệu danh sách sản phẩm hiển thị ra trang chủ) để chia tải đọc-ghi cho CSDL, ngăn ngừa hiện tượng nghẽn cổ châu (Database Bottleneck).

---

## 8. Future Enhancement (Định hướng phát triển tương lai)

Hệ thống Smart E-Shop được thiết kế kiến trúc dạng mở để dễ dàng tích hợp các tính năng nâng cao trong các pha phát triển tiếp theo:
1.  **Hệ thống gợi ý thông minh (Recommendation System):** Tích hợp các thuật toán Machine Learning (Collaborative Filtering / Content-based) để phân tích hành vi duyệt sản phẩm và đề xuất các sản phẩm điện thoại/laptop phù hợp cho khách hàng nhằm tăng tỷ lệ chuyển đổi đơn hàng.
2.  **Chuyển đổi kiến trúc Microservices:** Khi quy mô người dùng tăng từ hàng chục ngàn lên hàng triệu active users, hệ thống sẽ được tách nhỏ thành các dịch vụ độc lập (Auth Service, Product Service, Order Service, Notification Service) giao tiếp qua API Gateway và Event Bus (Kafka).
3.  **Hệ thống tích điểm và thành viên thân thiết (Loyalty Program):** Bổ sung cơ chế tích lũy điểm thưởng khi mua hàng, thăng hạng thành viên (Vàng, Bạc, Kim Cương) và tự động áp dụng các mã giảm giá cá nhân hóa.

---

## 9. Conclusion (Kết luận)

Tài liệu Đặc tả Yêu cầu Phần mềm (SRS) này đã chuyển hóa thành công các yêu cầu nghiệp vụ sơ bộ của khách hàng thành các thông số kỹ thuật chi tiết, có cấu trúc khoa học và khả thi cao dưới góc nhìn của Senior System Analyst và Lead Architect. Việc tuân thủ nghiêm ngặt tài liệu này trong suốt vòng đời phát triển dự án (SDLC) sẽ là nền tảng vững chắc để xây dựng một hệ thống thương mại điện tử **Smart E-Shop** hiện đại, an toàn, bảo mật và vận hành bền bỉ dưới tải trọng lớn.
