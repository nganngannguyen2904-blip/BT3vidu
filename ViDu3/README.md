# Ví dụ 3 - Shop Spring Boot 4.1.1 + Spring Security + OTP + Cloudinary + CRUD

Project `shop-springboot-4-1-1` xây dựng đầy đủ các chức năng:
- Register xác nhận OTP qua email, gửi lại OTP (`resend-register-otp`)
- Login lưu session với Spring Security 7
- Forgot Password / Reset Password xác nhận OTP qua email
- CRUD, tìm kiếm và phân trang bảng `Users` (dành cho `ROLE_ADMIN`) + đếm tổng User và số Product của từng User
- CRUD, tìm kiếm và phân trang bảng `Products` + upload/xóa ảnh trên Cloudinary
- Chuyển đổi Entity <-> DTO bằng MapStruct 1.6.3

## Hướng dẫn chạy project
1. Khởi tạo database `webst3` trên SQL Server và chạy `src/main/resources/data.sql` để thêm `ROLE_USER` và `ROLE_ADMIN`.
2. Sao chép `.env.example` thành `.env` và điền thông tin SQL Server, Gmail SMTP và Cloudinary.
3. Chạy ứng dụng Maven (`ShopApplication.java`).
