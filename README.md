# LAMS – Lab Alert Management System

Hệ thống web báo cáo, theo dõi và cảnh báo sự cố thiết bị tại phòng thực hành máy tính.

- **Người gửi báo cáo** quét mã QR dán trên thiết bị, gửi báo cáo bằng điện thoại, không cần đăng nhập.
- **Kỹ thuật viên** tiếp nhận sự cố, cập nhật trạng thái, ghi chú sửa chữa, xem thiết bị cần chú ý.
- **Quản trị viên** quản lý phòng máy, thiết bị, mã QR, tài khoản kỹ thuật viên, loại lỗi; xem thống kê và cảnh báo
  (thiết bị có từ 3 sự cố trong 30 ngày gần nhất).

## 1. Yêu cầu cài đặt

| Thành phần | Phiên bản |
|---|---|
| JDK | 17 trở lên |
| Maven | 3.9 trở lên |
| MySQL | 8.0.16 trở lên |

Kiểm tra bằng CMD (mỗi lệnh phải in ra phiên bản):
```cmd
java -version
mvn -version
mysql --version
```

## 2. Các lệnh chạy dự án (CMD)

Trước khi chạy, mở `src\main\resources\application.properties` và sửa mật khẩu MySQL cho đúng máy của bạn:
```properties
spring.datasource.username=root
spring.datasource.password=<mật khẩu MySQL của bạn>
```

## Sau đó mở CMD và chạy lần lượt:
cd /d <đường dẫn thư mục LAMS>

mysql -u root -p --default-character-set=utf8mb4 < database\lams.sql

mvn spring-boot:run

## 3. Địa chỉ truy cập

Mở trình duyệt và vào: <http://localhost:8080>

(Tự chuyển đến trang đăng nhập: <http://localhost:8080/login>)

## 4. Tài khoản đăng nhập

| Vai trò | Tên đăng nhập | Mật khẩu |
|---|---|---|
| Quản trị viên | `admin01` | `Admin@123` |
| Kỹ thuật viên | `ktv01` | `Ktv@12345` |
| Kỹ thuật viên | `ktv02` | `Ktv@12345` |
| Kỹ thuật viên (bị khóa) | `ktv03` | không đăng nhập được |