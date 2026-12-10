# Ví dụ 1 - Spring Boot 4 + Spring Security 7 + MapStruct + Thymeleaf

Project `springboot1-8`: chức năng đăng nhập bằng email với Spring Security 7, MapStruct và Thymeleaf (không sử dụng Layout Dialect), hiển thị thông tin người dùng tại `fragments/header.html`.

## Công nghệ sử dụng
- Spring Boot 4.1.1 (Java 26)
- Spring Security 7
- Spring Data JPA + SQL Server
- MapStruct 1.6.3 + Lombok
- Thymeleaf + `thymeleaf-extras-springsecurity6`

## Hướng dẫn cấu hình
1. Sao chép file `.env.example` thành `.env`:
   ```bash
   cp .env.example .env
   ```
2. Cập nhật các biến môi trường trong `.env` (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, SMTP, Cloudinary, tài khoản admin mẫu).
3. Khởi chạy SQL Server với database tương ứng và chạy ứng dụng Maven.
