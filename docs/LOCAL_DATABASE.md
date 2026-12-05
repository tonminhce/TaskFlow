# PostgreSQL local với Docker Compose

Môi trường dùng PostgreSQL **18.7** trên **Alpine 3.24**, ghim theo digest.
Docker Compose gắn volume bền vững tại `/var/lib/postgresql`, chỉ mở cổng
`127.0.0.1:15432`, xác thực bằng SCRAM và kiểm tra sức khỏe bằng kết nối
đã xác thực của tài khoản runtime. [PostgreSQL Official Image](https://hub.docker.com/_/postgres).

Các lệnh dưới đây giống hệt nhau trên Windows, macOS và Linux. Không cần script
riêng cho từng hệ điều hành, chỉ cần Docker (Docker Desktop dùng Linux containers).

## Khởi động và kiểm tra

Từ thư mục gốc:

```sh
docker compose up -d --wait --wait-timeout 90
docker compose ps
```

Kiểm tra một phiên SQL client đã xác thực.

```sh
docker compose exec -T postgres sh -c 'PGPASSWORD="$FLOWENGINE_APP_PASSWORD" psql -X -w -h 127.0.0.1 -U flowengine_app -d flowengine -c "\conninfo"'
```

Dùng `docker compose logs --tail 50 postgres` để xem lỗi khởi tạo.
Dùng `docker compose stop` để dừng dịch vụ và giữ dữ liệu. Dùng
`docker compose down -v` để xóa cả dữ liệu và khởi tạo lại.

## Mật khẩu và cấu hình

Mật khẩu mặc định chỉ dành cho máy phát triển vì cổng chỉ nghe trên loopback.
Muốn đổi, đặt biến môi trường hoặc tạo file `.env` ở thư mục gốc (đã nằm ngoài Git).
Compose tự đọc `.env` trên mọi hệ điều hành.

```dotenv
FLOWENGINE_DB_PORT=15433
FLOWENGINE_APP_PASSWORD=...
FLOWENGINE_MIGRATOR_PASSWORD=...
FLOWENGINE_ADMIN_PASSWORD=...
```

PostgreSQL chỉ tạo tài khoản khi volume còn trống. Đổi mật khẩu sau khi đã khởi
tạo không cập nhật database, nên chạy `docker compose down -v` trước.
Nếu đổi `FLOWENGINE_DB_PORT`, đặt thêm `FLOWENGINE_DB_URL` cho ứng dụng cho khớp.

## Thông tin kết nối

| Mục | Giá trị |
| --- | --- |
| Host trên máy local | `127.0.0.1` |
| Cổng trên máy local | `15432` mặc định |
| Database | `flowengine` |
| Runtime | `flowengine_app`, biến `FLOWENGINE_APP_PASSWORD` |
| Migration | `flowengine_migrator`, biến `FLOWENGINE_MIGRATOR_PASSWORD` |
| Quản trị local | `flowengine_admin`, biến `FLOWENGINE_ADMIN_PASSWORD` |

Tài khoản migration sở hữu database. Tài khoản runtime là tài khoản đăng
nhập riêng, không sở hữu database hay có quyền quản trị. Khi đến SPEC-008,
chủ dự án thiết kế schema, migration và quyền truy cập trên các đối tượng
nghiệp vụ. [SPEC-008](../specs/008-postgresql-workflow-runtime/spec.md).

## Dùng JDBC hoặc Spring Boot

Adapter JDBC đọc `FLOWENGINE_DB_URL`, `FLOWENGINE_DB_USER` và
`FLOWENGINE_DB_PASSWORD`. [Cấu hình Hikari](../infra/postgres/application-local.yml)
đã có giá trị mặc định khớp với Compose, nên không cần nạp biến nào khi chạy local.
Chỉ đặt biến khi cần đổi, ví dụ để chạy migration bằng tài khoản migration
(`FLOWENGINE_DB_USER=flowengine_migrator` cùng mật khẩu tương ứng).

URL mặc định đặt giới hạn kết nối, giới hạn chờ đọc socket, TCP keepalive và
tên ứng dụng cho phiên database. TLS tắt cho đường loopback local. Khi triển khai
tới máy khác, cấu hình endpoint được xác thực bằng TLS và cấp credential qua cơ
chế secrets của môi trường triển khai. [Tùy chọn pgJDBC](https://jdbc.postgresql.org/documentation/use/).

Khi adapter Spring Boot có pgJDBC và HikariCP, nạp cấu hình ngoài classpath:

```sh
export SPRING_CONFIG_ADDITIONAL_LOCATION='file:./infra/postgres/application-local.yml'
```

PowerShell: `$env:SPRING_CONFIG_ADDITIONAL_LOCATION = 'file:./infra/postgres/application-local.yml'`.
Hoặc đặt biến này trong Run configuration của IDE để dùng chung cho mọi hệ.

Pool mặc định giữ ít nhất 2 và tối đa 8 kết nối mỗi JVM, với thời gian chờ
mượn kết nối 3 giây. Compose đặt `max_connections=50` cho cả PostgreSQL. Khi thêm
nhiều JVM, tính tổng pool của các tiến trình và chừa chỗ cho migration và quản trị
trước khi tăng `FLOWENGINE_DB_POOL_MAX`. [Cấu hình Spring Boot](https://docs.spring.io/spring-boot/appendix/application-properties/index.html) ·
[HikariCP](https://github.com/brettwooldridge/HikariCP).
