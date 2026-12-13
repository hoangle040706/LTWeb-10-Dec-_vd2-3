# IOTSTAR SHOP — Ví dụ 2 và 3

Một dự án Spring Boot 4.1.1, Spring Security 7, Java 21, Thymeleaf + Layout Dialect, JPA và MapStruct. Giao diện dùng cùng theme “Cửa hàng ấm” của Ví dụ 1.

## Chạy ngay sau khi pull

Cần Java 21 và kết nối Internet ở lần chạy Maven đầu tiên để tải dependency. Tại thư mục dự án:

```bash
./mvnw spring-boot:run
```

Mở `http://localhost:8080/login` (máy chủ mặc định chỉ nghe tại `127.0.0.1`). Không cần cài SQL Server, SMTP hay Cloudinary cho bản demo. Dữ liệu H2 nằm trong bộ nhớ và sẽ tạo lại khi khởi động.

| Vai trò | Username | Email | Mật khẩu |
| --- | --- | --- | --- |
| ADMIN | `admin` | `admin@iotstar.local` | `admin123` |
| USER | `user` | `user@iotstar.local` | `user123` |

Đăng nhập bằng username hoặc email. OTP đăng ký và đặt lại mật khẩu được in trong console dưới dạng `[DEMO OTP]`; ảnh sản phẩm được lưu tại `.data/uploads/` và phục vụ qua `/uploads/`. Thư mục `.data/` đã được bỏ qua bởi Git. Vì H2 demo là bộ nhớ, sản phẩm và tài khoản tạo thêm sẽ mất sau khi tắt ứng dụng.

## Chức năng

- **Ví dụ 2:** đăng nhập tùy biến, hiển thị họ tên và ảnh đại diện trong header, Thymeleaf Layout Dialect.
- **Ví dụ 3:** đăng ký và xác nhận OTP, gửi lại OTP, đăng nhập session, đăng xuất, quên/đổi mật khẩu, CRUD người dùng và sản phẩm, tìm kiếm, phân trang, số lượng người dùng/sản phẩm. USER chỉ xem và quản lý sản phẩm của mình; ADMIN xem và quản lý toàn bộ. Form dùng CSRF; OTP băm bằng BCrypt, hết hạn sau 5 phút, tối đa 5 lần thử và chỉ dùng một lần.
- Ảnh sản phẩm: PNG/JPEG tối đa 5 MB và 4000 px mỗi chiều. Bản demo lưu cục bộ; profile `full` tải lên Cloudinary.

## Profile `full`: SQL Server + SMTP + Cloudinary

Tạo database SQL Server trước. Đặt biến môi trường bằng thông tin của **bạn**, rồi chạy:

```bash
export DB_URL='jdbc:sqlserver://localhost:1433;databaseName=iotstar;encrypt=true;trustServerCertificate=true'
export DB_USERNAME='...'
export DB_PASSWORD='...'
export SMTP_HOST='...'
export SMTP_PORT='587'
export SMTP_USERNAME='...'
export SMTP_PASSWORD='...'
export SMTP_FROM='...'
export CLOUDINARY_URL='cloudinary://API_KEY:API_SECRET@CLOUD_NAME'
export ADMIN_EMAIL='admin@example.com'
export ADMIN_PASSWORD='...'
./mvnw spring-boot:run -Dspring-boot.run.profiles=full
```

`ADMIN_EMAIL` và `ADMIN_PASSWORD` tạo tài khoản ADMIN ban đầu nếu email chưa có. Profile `full` không tạo tài khoản demo; OTP được gửi qua SMTP. Ví dụ URL SQL Server trên dùng `trustServerCertificate=true` cho máy local; khi triển khai thật, dùng chứng chỉ hợp lệ và bỏ tùy chọn đó. Không commit file `.env` hoặc mật khẩu lên Git.

## Kiểm thử

```bash
./mvnw test
```

Các test kiểm tra đăng nhập, quyền ADMIN/USER, OTP, CRUD và phạm vi sở hữu sản phẩm. Tích hợp thật với SQL Server, SMTP và Cloudinary cần tài khoản dịch vụ; test tự động chạy trên H2 demo.
