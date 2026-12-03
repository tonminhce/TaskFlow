# PostgreSQL local với Docker Compose

Môi trường dùng PostgreSQL **18.7** trên **Alpine 3.24**, ghim theo digest.
Docker Compose gắn volume bền vững tại `/var/lib/postgresql`, chỉ mở cổng
`127.0.0.1:15432`, xác thực bằng SCRAM và kiểm tra sức khỏe bằng kết nối
đã xác thực của tài khoản runtime. [PostgreSQL Official Image](https://hub.docker.com/_/postgres) ·
[Docker Compose secrets](https://docs.docker.com/compose/how-tos/use-secrets/).

## Khởi động và kiểm tra

Từ thư mục gốc, chạy trong PowerShell 7 khi Docker Desktop đang dùng Linux containers.

```powershell
.\infra\postgres\New-LocalSecrets.ps1
docker compose up -d --wait --wait-timeout 90
docker compose ps
```

Script chỉ tạo file credential còn thiếu. Các file trong
`infra/postgres/secrets/` nằm ngoài Git. PostgreSQL tạo các tài khoản và
database khi volume còn trống. Giữ credential cùng với volume, vì việc sửa
file secret không tự cập nhật mật khẩu đã lưu trong database.

Kiểm tra một phiên SQL client đã xác thực mà không in mật khẩu.

```powershell
docker compose exec -T postgres sh -ec 'PGPASSWORD="$(cat /run/secrets/postgres_app_password)" psql -X -w -h 127.0.0.1 -U flowengine_app -d flowengine -c "\conninfo"'
```

Dùng `docker compose logs --tail 50 postgres` để xem lỗi khởi tạo.
Dùng `docker compose stop` để dừng dịch vụ và giữ dữ liệu. Nếu cổng mặc định
đã được dùng, đặt `$env:FLOWENGINE_DB_PORT = '15433'` trong cùng phiên PowerShell
trước khi khởi động và thiết lập kết nối.

## Thông tin kết nối

| Mục | Giá trị |
| --- | --- |
| Host trên máy local | `127.0.0.1` |
| Cổng trên máy local | `15432` mặc định |
| Host và cổng trong mạng Compose | `postgres:5432` |
| Database | `flowengine` |
| Runtime | `flowengine_app` và file `postgres_app_password` |
| Migration | `flowengine_migrator` và file `postgres_migrator_password` |
| Quản trị local | `flowengine_admin` và file `postgres_admin_password` |

Tài khoản migration sở hữu database. Tài khoản runtime là tài khoản đăng
nhập riêng, không sở hữu database hay có quyền quản trị. Khi đến SPEC-006,
chủ dự án thiết kế schema, migration và quyền truy cập trên các đối tượng
nghiệp vụ. [SPEC-006](../specs/006-persistent-workflow-runtime/spec.md).

## Dùng JDBC hoặc Spring Boot

Nạp biến cho tiến trình Java bằng một trong hai lệnh dưới đây trong phiên
PowerShell sẽ khởi chạy ứng dụng. Chọn `Migration` chỉ cho tiến trình migration.

```powershell
.\infra\postgres\Set-LocalConnection.ps1
# Hoặc dùng một phiên PowerShell riêng cho migration.
.\infra\postgres\Set-LocalConnection.ps1 -Role Migration
```

Adapter JDBC dùng `FLOWENGINE_DB_URL`, `FLOWENGINE_DB_USER` và
`FLOWENGINE_DB_PASSWORD`. URL local đặt giới hạn kết nối, giới hạn chờ đọc
socket, TCP keepalive và tên ứng dụng cho phiên database. TLS ở URL này
được tắt cho đường loopback local. Khi triển khai tới máy khác, cấu hình
endpoint được xác thực bằng TLS và cấp credential qua cơ chế secrets của
môi trường triển khai. [Tùy chọn pgJDBC](https://jdbc.postgresql.org/documentation/use/).

Khi adapter Spring Boot có pgJDBC và HikariCP, có thể nạp cấu hình ngoài
classpath từ thư mục gốc.

```powershell
$env:SPRING_CONFIG_ADDITIONAL_LOCATION = 'file:./infra/postgres/application-local.yml'
```

[Cấu hình Hikari](../infra/postgres/application-local.yml) mặc định giữ ít
nhất 2 và tối đa 8 kết nối mỗi JVM, với thời gian chờ mượn kết nối 3 giây.
Compose đặt `max_connections=50` cho cả PostgreSQL. Khi thêm nhiều JVM, tính
tổng pool của các tiến trình và chừa chỗ cho migration và quản trị trước
khi tăng `FLOWENGINE_DB_POOL_MAX`. [Cấu hình Spring Boot](https://docs.spring.io/spring-boot/appendix/application-properties/index.html) ·
[HikariCP](https://github.com/brettwooldridge/HikariCP).
