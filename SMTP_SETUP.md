# Cấu hình gửi OTP qua email

Không cần cấu hình biến môi trường trên Tomcat. Điền thông tin SMTP vào file cục bộ `src/main/resources/smtp.properties`:

```properties
smtp.host=smtp.gmail.com
smtp.port=587
smtp.username=your-email@gmail.com
smtp.password=your-new-app-password
smtp.from=your-email@gmail.com
```

`.gitignore` đã loại file `smtp.properties` khỏi Git; chỉ file mẫu được commit. Với Gmail, bật xác minh 2 bước và dùng App Password mới thay cho mật khẩu đăng nhập. Không commit file cấu hình thật hoặc chia sẻ mật khẩu qua chat.
Sau khi tạo file, refresh project và publish/restart Tomcat để WTP đưa cấu hình vào ứng dụng.

OTP có 6 chữ số, hết hạn sau 5 phút và tối đa 5 lần nhập. Không cần thêm cột hoặc bảng OTP vào database.
