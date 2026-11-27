# Hệ Thống Bán Đồng Hồ Thời Trang
Hệ thống thương mại điện tử chuyên cung cấp đồng hồ thời trang với giao diện hiện đại và trải nghiệm người dùng tối ưu. Dự án được xây dựng theo kiến trúc sạch (Clean Architecture) đảm bảo khả năng mở rộng và bảo trì.

## Công nghệ sử dụng
### Backend
- **Ngôn ngữ:** Java 21
- **Framework:** Spring Boot
- **Database:** MySQL 8.0
- **ORM:** Spring Data JPA / Hibernate
- **Thư viện:** Lombok, MapStruct, Validation API, Spring Security.

### Frontend
- **Framework:** React 19 (Vite)
- **Routing:** React Router Dom v7
- **Quản lý trạng thái:** Zustand, React Query
- **Thư viện:** Axios, React Hot Toast, Recharts, Lucide React
- **Styling:** TailwindCSS

## Tính năng chính

### Dành cho Khách hàng (Giao diện Người dùng)
- **Trang chủ:** Xem các thông tin nổi bật, biểu ngữ khuyến mãi và danh sách các sản phẩm mới nhất.
  ![Trang chủ](public_images/image.png)
  *Hình: Giao diện trang chủ khách hàng*

- **Đăng nhập, đăng ký:** Đăng ký tài khoản mới hoặc đăng nhập vào hệ thống để mua hàng và sử dụng các tiện ích. Hỗ trợ đăng nhập bằng Google.
  ![Đăng nhập](public_images/image-1.png)
  *Hình: Giao diện đăng nhập*
  
  ![Đăng ký](public_images/image-2.png)
  *Hình: Giao diện đăng ký tài khoản*

- **Quản lý hồ sơ cá nhân:** Xem và cập nhật thông tin cá nhân, thay đổi mật khẩu và địa chỉ giao hàng.
  ![Hồ sơ cá nhân](public_images/image-3.png)
  *Hình: Giao diện Quản lý hồ sơ cá nhân*

- **Tìm kiếm và xem chi tiết sản phẩm:** Tra cứu sản phẩm, chọn các biến thể về màu sắc hoặc dây đeo và xem thông số kỹ thuật chi tiết.
  ![Tìm kiếm](public_images/image-4.png)
  *Hình: Giao diện chức năng tìm kiếm*

- **Giỏ hàng và mua hàng:** Quản lý các sản phẩm đã thêm vào giỏ, nhập địa chỉ nhận hàng, chọn phương thức thanh toán và tiến hành đặt hàng.
  ![Giỏ hàng](public_images/image-5.png)
  *Hình: Giao diện Quản lý giỏ hàng*
  
  ![Thanh toán](public_images/image-6.png)
  *Hình: Giao diện nhập địa chỉ giao hàng và thanh toán*

- **Theo dõi và hủy đơn hàng:** Xem lại lịch sử các đơn đã đặt, theo dõi trạng thái giao hàng hoặc hủy đơn nếu đổi ý.
  ![Lịch sử đơn hàng](public_images/image-7.png)
  *Hình: Giao diện lịch sử đặt hàng*

- **Bình luận và đánh giá sản phẩm:** Đóng góp ý kiến và đánh giá sao về chất lượng sản phẩm sau khi mua hàng.
  ![Đánh giá](public_images/image-8.png)
  *Hình: Giao diện bình luận đánh giá*

- **Đọc tin tức và Blog:** Cập nhật các bài viết, tin tức mới nhất về thế giới đồng hồ.
  ![Blog](public_images/image-9.png)
  *Hình: Giao diện Xem danh sách tin tức & blog*

### Dành cho Quản trị viên (Giao diện Trang Quản trị)
- **Trang chủ Admin:** Theo dõi biểu đồ thống kê tổng quan về doanh thu, số lượng đơn hàng và tình hình hoạt động của website.
  ![Trang chủ admin](public_images/image-10.png)
  *Hình: Giao diện trang chủ admin*

- **Quản lý Danh mục và Thuộc tính đồng hồ:** Quản lý danh mục, thương hiệu, kiểu dáng, loại máy và chất liệu của các mẫu đồng hồ.
  ![Quản lý thương hiệu](public_images/image-11.png)
  *Hình: Giao diện quản lý thương hiệu*

- **Quản lý Sản phẩm và Biến thể:** Thêm, sửa, xóa thông tin sản phẩm và các phiên bản biến thể màu sắc, dây đeo khác nhau.
  ![Quản lý sản phẩm](public_images/image-12.png)
  *Hình: Giao diện quản lý sản phẩm*

- **Quản lý Kho hàng và Mã định danh:** Quản lý chi tiết kho hàng và theo dõi từng chiếc đồng hồ vật lý thông qua mã Serial duy nhất.
  ![Danh sách tồn kho](public_images/image-13.png)
  *Hình: Giao diện danh sách tồn kho*

- **Quản lý Đơn hàng trực tuyến:** Quản lý các đơn hàng khách hàng đã mua, xem chi tiết và thay đổi trạng thái đơn hàng.
  ![Duyệt đơn hàng](public_images/image-14.png)
  *Hình: Giao diện duyệt đơn hàng*

- **Quản lý Nhập hàng và Luân chuyển nội bộ:** Lập phiếu nhập hàng từ nhà cung cấp và tạo phiếu luân chuyển hàng hóa giữa các chi nhánh.
  ![Phiếu nhập kho](public_images/image-15.png)
  *Hình: Giao diện Quản lý phiếu nhập kho*
  
  ![Kiểm tra tồn kho](public_images/image-16.png)
  *Hình: Giao diện kiểm tra tồn kho*
  
  ![Phiếu luân chuyển](public_images/image-17.png)
  *Hình: Giao diện Quản lý phiếu luân chuyển*

- **Quản lý Mã giảm giá:** Tạo và cấu hình các mã giảm giá, thiết lập thời gian áp dụng và giá trị đơn hàng tối thiểu.
  ![Mã giảm giá](public_images/image-18.png)
  *Hình: Giao diện Quản lý Mã giảm giá*

- **Quản lý Người dùng và Phân quyền:** Quản lý tài khoản khách hàng và phân quyền thao tác cho nhân viên theo từng chi nhánh làm việc.
  ![Người dùng](public_images/image-19.png)
  *Hình: Giao diện Quản lý người dùng*

- **Quản lý Nội dung:** Kiểm duyệt bình luận, đánh giá của khách hàng cũng như đăng tải các bài viết tin tức.
  ![Bình luận đánh giá](public_images/image-20.png)
  *Hình: Giao diện Quản lý Bình luận và đánh giá*
  
  ![Bài viết](public_images/image-21.png)
  *Hình: Giao diện Quản lý bài viết*

- **Thống kê và Báo cáo doanh thu:** Xem và xuất các báo cáo chi tiết về doanh thu, lợi nhuận và hiệu quả kinh doanh theo thời gian.
  ![Thống kê](public_images/image-22.png)
  *Hình: Giao diện Thống kê*

## Hướng dẫn cài đặt và chạy
### Yêu cầu môi trường

- JDK 21.
- Maven 3.9+ (hoặc Maven Wrapper khi wrapper hoạt động trên shell đang dùng).
- Node.js tương thích Vite 8 và npm.
- MySQL 8.0.
- Keycloak cho đăng nhập/JWT.
- Credential hợp lệ cho các tích hợp thực sự sử dụng: GHN, VNPay, Cloudinary và SMTP.

Không commit secret. File `Backend/src/main/resources/application-dev.yaml` được ignore và chỉ dành cho cấu hình local. Trong CI/production, truyền secret bằng biến môi trường hoặc secret manager.

### 1. Chuẩn bị Database
- Tạo database MySQL với tên tương ứng trong file `application.yaml`.
- Khởi động MySQL Server.

### 2. Chạy Backend (Spring Boot)
- Mở thư mục `Backend`.
- Chạy ứng dụng bằng lệnh:
  ```bash
  ./mvnw spring-boot:run
  ```

### 3. Chạy Frontend (React)
- Mở một terminal mới, di chuyển vào thư mục `Frontend`:
  ```bash
  cd Frontend
  npm install
  npm run dev
  ```
- Truy cập giao diện khách hàng và quản trị tại: `http://localhost:5173`

### 4. Cấu hình môi trường

Frontend hỗ trợ:

```env
VITE_API_BASE_URL=http://localhost:8080/api/v1
```

Backend hỗ trợ danh sách CORS phân tách bằng dấu phẩy:

```properties
app.cors.allowed-origins=http://localhost:5173
```

Các giá trị database, Keycloak, mail, GHN, VNPay và Cloudinary cần được cung cấp theo các key trong `Backend/src/main/resources/application.yaml`; không đưa giá trị bí mật vào tài liệu hoặc Git.

### 5. Build và test

Backend:

```bash
cd Backend
mvn test
```

Frontend:

```bash
cd Frontend
npm run build
npm run lint
```

Lưu ý: test `contextLoads` hiện khởi tạo toàn Spring context. Muốn kiểm thử tích hợp database có ý nghĩa, cần khởi động MySQL test và dùng cấu hình test tách biệt. `npm run lint` hiện vẫn còn technical debt được liệt kê trong `CODE_REVIEW_REPORT.md`.

## Cấu trúc Thư mục và Kiến trúc Dự án
Dự án được tổ chức theo mô hình **Clean Architecture (Domain-Driven Design - DDD Lite)**, chia tách rõ ràng giữa nghiệp vụ lõi (Business Logic) và các chi tiết kỹ thuật (Infrastructure/API).

```text
Backend/src/main/java/com/stu/edu/vn/Backend/
├── domain/                # Lớp nghiệp vụ lõi (Core)
│   ├── model/             # Các Domain Model chính (Pure Java, không JPA)
│   ├── service/           # Các Domain Service chứa rule nghiệp vụ, validation
│   ├── repository/        # Định nghĩa Interface cho Repository (Ports)
│   └── exception/         # Các định nghĩa lỗi (ErrorCode, BusinessException)
├── application/           # Lớp ứng dụng (Orchestration)
│   └── services/          # Điều phối luồng xử lý (Use Cases), quản lý Transaction
├── infrastructure/        # Lớp hạ tầng (Details)
│   ├── persistence/       # Tương tác Database
│   │   ├── entity/        # Chứa các Entity mapping với bảng trong DB
│   │   └── repository/    # Triển khai Interface Repository (Adapters) & JpaRepository
│   ├── config/            # Các cấu hình Spring Boot, Security, CORS,...
│   └── integration/       # Giao tiếp dịch vụ bên ngoài (Email, GHN, VNPay, Cloudinary,...)
└── interfaces/            # Lớp giao tiếp (Entry Points)
    ├── rest/              # Các REST Controller tiếp nhận Request từ Frontend
    ├── dto/               # Data Transfer Objects (Dữ liệu vào/ra API)
    └── mapper/            # Chuyển đổi giữa DTO và Domain Model (MapStruct)
```
