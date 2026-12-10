# Ví dụ 2 & Ví dụ 3 - Spring Boot 4 + Spring Security 7

Branch `ViDu23` chứa source code của **Ví dụ 2** và **Ví dụ 3** được tách thành 2 thư mục riêng biệt:

- **`ViDu2/` (`springboot1-9`)**: Custom Login bằng `username` hoặc `email`, hiển thị `fullName`, `images`, `role` ở `fragments/header.html` bằng Thymeleaf Layout Dialect + Spring Boot 4.1.1 + Spring Security 7 + MapStruct 1.6.3.
- **`ViDu3/` (`shop-springboot-4-1-1`)**: Ứng dụng hoàn chỉnh gồm Register/Forgot Password xác thực OTP qua email, Login lưu session, upload ảnh lên Cloudinary, CRUD + tìm kiếm + phân trang cho `Users` và `Products`.

## Lưu ý bảo mật
- Không commit file `.env` chứa thông tin kết nối thật lên Git.
- Mỗi project đều có file `.env.example` để bạn sao chép thành `.env` và điền thông tin cấu hình cục bộ trước khi chạy.
