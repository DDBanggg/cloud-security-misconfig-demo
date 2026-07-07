# PortTrack Cloud Security Lab

PortTrack là ứng dụng mô phỏng đầu tư được cấu hình **cố ý không an toàn** để trình diễn 5 lỗi cloud phổ biến trên một luồng tấn công duy nhất. Lab chỉ dùng credentials giả và chỉ publish dịch vụ lên `127.0.0.1`.

## Khởi động

Yêu cầu: Docker Desktop đang chạy.

```powershell
docker compose up --build -d
docker compose ps
```

Truy cập:

| Dịch vụ | URL |
|---|---|
| PortTrack Web | http://localhost:5173 |
| Backend API | http://localhost:8081 |
| MinIO API | http://localhost:9000 |
| MinIO Console | http://localhost:9002 |
| MySQL | `localhost:3306` |

Tài khoản ứng dụng:

| Vai trò | Username | Password |
|---|---|---|
| Giảng viên | `lecturer_demo` | `Lecturer@123` |
| Sinh viên | `student_demo` | `Student@123` |

MinIO dùng credentials cố ý bị lộ trong file `.env`.

## Năm lỗi được mô phỏng

1. **Rò rỉ dữ liệu:** bucket `porttrack-submissions` cho phép anonymous download; MySQL publish cổng host và backend dùng tài khoản root.
2. **Chiếm tài khoản:** JWT sống 7 ngày, lưu trong `localStorage`, bị ghi nguyên token vào log và không thể revoke.
3. **IAM kém:** người đăng ký tự chọn role `LECTURER`; backend dùng chung MinIO root account.
4. **Lộ secrets:** `.env` nằm trực tiếp trong source tree; API `/api/debug/config` công khai database, MinIO và JWT credentials giả.
5. **Không mã hóa:** frontend, backend, MySQL và MinIO giao tiếp không TLS; báo cáo được lưu plaintext, không dùng SSE.

## Trình diễn

Chạy toàn bộ chuỗi:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\demo.ps1
```

Hoặc chạy riêng từng bước:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\demo.ps1 -Scenario 1
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\demo.ps1 -Scenario 2
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\demo.ps1 -Scenario 3
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\demo.ps1 -Scenario 4
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\demo.ps1 -Scenario 5
```

Luồng đề xuất: mở PortTrack và thao tác như một website bình thường, đăng nhập `student_demo` để xem hoặc upload báo cáo, sau đó chạy script và mở MinIO Console để lần lượt phát hiện các cấu hình không an toàn.

## Reset

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\reset.ps1
```

Lệnh reset xóa volumes MySQL/MinIO, build lại image và tạo lại dữ liệu mẫu.

## Cấu trúc

```text
backend/          Spring Boot API, JWT và MinIO client
frontend/         Giao diện React nguyên bản của PortTrack
infrastructure/   MySQL schema, MinIO policy và dữ liệu mẫu
scripts/          Demo attack flow và reset
docker-compose.yml
.env              Demo-only leaked secrets
```

> Không deploy lab lên Internet và không thay credentials giả bằng credentials thật.
