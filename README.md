# Hệ thống quản lý nghỉ phép với Camunda BPM và Spring Boot

Đây là ứng dụng mẫu cho quy trình xin nghỉ phép sử dụng Camunda BPM 7 và Spring Boot.

## Yêu cầu

- Java 11 trở lên
- Maven
- MySQL

## Cấu hình

- Kết nối MySQL: Mặc định ứng dụng sẽ kết nối đến MySQL với tài khoản `root` và mật khẩu `Lamub123@`
- Nếu bạn muốn thay đổi cấu hình, vui lòng cập nhật trong file `src/main/resources/application.properties`

## Cách chạy

1. Clone repository
2. Từ thư mục gốc của dự án, chạy:

```
mvn clean install
mvn spring-boot:run
```

Hoặc, nếu bạn sử dụng IDE như IntelliJ IDEA hoặc Eclipse:
- Mở dự án
- Chạy `LeaveRequestApplication.java` như một ứng dụng Java

## Sử dụng

### Đăng nhập

Có 3 tài khoản mặc định được tạo khi khởi động:

1. Admin:
   - Username: `admin`
   - Password: `admin`
   - Role: `ADMIN`

2. Manager:
   - Username: `manager`
   - Password: `manager`
   - Role: `MANAGER`

3. Employee:
   - Username: `employee`
   - Password: `employee`
   - Role: `EMPLOYEE`

### RESTful API

#### Xác thực

```
POST /api/auth/login
Content-Type: application/json

{
    "username": "employee",
    "password": "employee"
}
```

Phản hồi:

```
{
    "token": "eyJhbGciOiJIUzUxMiJ9...",
    "username": "employee",
    "role": "EMPLOYEE"
}
```

#### Tạo yêu cầu nghỉ phép (Employee)

```
POST /api/leave-requests
Authorization: Bearer {token}
Content-Type: application/json

{
    "leaveType": "ANNUAL_LEAVE",
    "startDate": "2025-08-01",
    "endDate": "2025-08-05",
    "reason": "Nghỉ phép thường niên"
}
```

#### Xem danh sách yêu cầu của tôi (Employee)

```
GET /api/leave-requests/my-requests
Authorization: Bearer {token}
```

#### Xem danh sách yêu cầu chờ phê duyệt (Manager)

```
GET /api/leave-requests/pending
Authorization: Bearer {token}
```

#### Xem chi tiết yêu cầu (Employee, Manager)

```
GET /api/leave-requests/{id}
Authorization: Bearer {token}
```

#### Phê duyệt/Từ chối yêu cầu (Manager)

```
POST /api/leave-requests/{id}/decision
Authorization: Bearer {token}
Content-Type: application/json

{
    "approved": true,
    "comments": "Đồng ý cho nghỉ phép"
}
```

### Camunda BPM

Bạn cũng có thể truy cập trang quản trị Camunda tại:

```
http://localhost:8080/camunda
```

Sử dụng tài khoản:
- Username: `admin`
- Password: `admin`

## Quy trình

1. Nhân viên tạo yêu cầu nghỉ phép
2. Trưởng phòng nhận yêu cầu và xem xét
3. Trưởng phòng phê duyệt hoặc từ chối
4. Nhân viên nhận thông báo về kết quả

## Xử lý lỗi thường gặp

### 1. Lỗi kết nối MySQL (Communications link failure)

Nguyên nhân có thể do:
- MySQL Server chưa được khởi động
- Sai thông tin kết nối (username/password)
- Firewall đang chặn kết nối đến cổng MySQL (3306)

Cách khắc phục:
- Kiểm tra MySQL đã chạy chưa: `net start mysql` hoặc kiểm tra trong Task Manager
- Xác nhận username/password trong `application.properties` đúng
- Kiểm tra cổng 3306 đã mở chưa hoặc thử đổi sang IP chính xác thay vì localhost
- Thử kết nối trực tiếp bằng công cụ như MySQL Workbench

### 2. Lỗi liên quan đến JAXB (javax.xml.bind.annotation.XmlElement)

Nguyên nhân: Từ Java 9 trở lên, JAXB không còn được đóng gói trong JDK

Cách khắc phục:
- Đã thêm các dependency JAXB vào pom.xml
- Nếu vẫn gặp lỗi, cần rebuild lại project: `mvn clean install -U`

### 3. Lỗi khi chuyển từ javax.* sang jakarta.* (Spring Boot 3.x)

Nguyên nhân: Spring Boot 3.x sử dụng Jakarta EE thay vì Java EE

Cách khắc phục:
- Đảm bảo tất cả các import sử dụng `jakarta.*` thay vì `javax.*`
- Kiểm tra lại tất cả các dependency đã tương thích với Jakarta EE

### 4. Không tương thích giữa Camunda và Spring Boot 3.x

Nguyên nhân: Camunda 7.18 chưa hỗ trợ đầy đủ Spring Boot 3.x

Giải pháp thay thế:
- Nếu vẫn gặp lỗi không thể giải quyết, hãy cân nhắc sử dụng Spring Boot 2.7.x với Java 17
