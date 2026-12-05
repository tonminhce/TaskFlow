# Dùng GitHub Spec Kit trong FlowEngine

FlowEngine dùng Spec Kit **1.4.7** với Codex và Claude Code skills. Mở
[START_HERE.md](../START_HERE.md) để chọn bài tập và
[danh mục task](MASTER_TASK_INDEX.md) để tra điều kiện tiên quyết. Các đặc tả
đã được chuẩn bị đến bước phân tích. Bạn tự thiết kế, viết mã và test.

## Thay đổi lộ trình ngày 2026-12-05

Lộ trình được tái cấu trúc thành 18 đặc tả. Các thư mục từ 003 trở đi đã được
đánh số lại và có bốn đặc tả mới: 003 (phòng thí nghiệm JVM), 007 (nhật ký
ghi trước), 010 (Spring Boot) và 012 (hiệu ứng bên ngoài, outbox). Xem
[đánh giá chương trình học](CURRICULUM_REVIEW.md). Mỗi task giờ theo
[vòng lặp kỹ thuật](learning/ENGINEERING_LOOP.md): tái hiện lỗi → hiểu cơ chế →
thiết kế → xây dựng → chứng minh bằng test → đánh giá đánh đổi.

## Thiết lập sau khi clone

Dùng PowerShell 7 tại thư mục gốc. Repo đã chứa các skill trong
`.agents/skills/` và script trong `.specify/scripts/powershell/`.
Chỉ cài CLI nếu bạn cần dùng các lệnh quản lý Spec Kit. Với `uv`, dùng bản
đã ghim bên dưới. [Bản phát hành Spec Kit 1.4.7](https://github.com/github/spec-kit/releases/tag/v1.4.7).

```powershell
uv tool install specify-cli --from 'git+https://github.com/github/spec-kit.git@v1.4.7'
specify version
```

### Tích hợp Claude Code và Codex

Repo đã cài đồng thời hai integration bằng Spec Kit 1.4.7. Codex là mặc định
và dùng skills trong `.agents/skills/`; Claude Code có bộ skills riêng trong
`.claude/skills/`. `CLAUDE.md` import `AGENTS.md` để phiên bản Claude Code cũ
hơn 2.1.277 cũng đọc được luật dự án. Xem trạng thái bằng:

```sh
specify integration status
```

Các file integration mới được nạp khi agent mở project/phiên làm việc. Không
cần restart máy; nếu agent đang chạy mà chưa thấy skill mới, mở phiên sau sẽ
nhận cấu hình. Với FlowEngine, luôn theo `AGENTS.md`: chỉ phân tích đến
`$speckit-analyze`, không chạy `$speckit-implement`.

Chọn đặc tả đang làm theo [đồ thị phụ thuộc](SPEC_DEPENDENCIES.md).
Ví dụ sau lưu lựa chọn cho checkout hiện tại để cả Codex Desktop và CLI
đều đọc được khi mở từ thư mục dự án. `.specify/feature.json` được Git bỏ qua.

```powershell
$feature = 'specs/001-java-concurrency-primitives'
if (-not (Test-Path -LiteralPath "$feature/spec.md")) {
    throw "Không tìm thấy đặc tả tại $feature."
}
@{ feature_directory = $feature } |
    ConvertTo-Json -Compress |
    Set-Content -LiteralPath .specify/feature.json -Encoding utf8NoBOM

.\.specify\scripts\powershell\check-prerequisites.ps1 -Json -RequireSpec -RequireTasks -IncludeTasks
```

Nếu chỉ cần chọn feature cho một phiên PowerShell, đặt
`$env:SPECIFY_FEATURE_DIRECTORY` thành đường dẫn feature rồi mở Codex từ phiên đó.
Biến môi trường có ưu tiên cao hơn file lựa chọn. Đổi nhánh Git và chọn feature
là hai thao tác riêng trong repo này.

## Làm việc với một đặc tả đã có

1. Đọc `spec.md`, `plan.md` và phần task tương ứng trong `tasks.md`.
   Dùng `research.md` và `quickstart.md` để xác định tài liệu cần đọc và
   cách kiểm chứng kết quả.
2. Nếu gặp yêu cầu mơ hồ, dùng `$speckit-clarify` cho điểm đó rồi đối chiếu
   `plan.md` và `tasks.md`. Dùng `$speckit-analyze` để rà độ nhất quán của
   các tài liệu trước khi làm.
3. Viết mã và test cho một task. Chạy `.\mvnw.cmd clean verify` và các
   bài kiểm tra liên quan do bạn viết. Khi nhờ review, nêu rõ task, invariant,
   thay đổi và bằng chứng chạy test. Sau review, bạn quyết định đánh dấu
   task hoàn thành. [Quy trình review](reviews/README.md).

Ví dụ yêu cầu review task đầu tiên từ thư mục gốc.

```powershell
codex "Review SPEC-001 T001 in my current Git changes. Follow AGENTS.md and the FlowEngine code review protocol."
```

## Chuẩn bị hoặc cập nhật đặc tả

Nhập các skill dưới đây trong cuộc trò chuyện Codex. Chạy từng bước và xem
kết quả trước khi chuyển sang bước tiếp theo. Khi đặc tả đã có sẵn, chỉ dùng
những bước cần để cập nhật nó.

| Skill | Đầu ra cần xem |
| --- | --- |
| `$speckit-constitution` | Quy tắc dự án trong `.specify/memory/constitution.md`. Dùng khi có thay đổi quy tắc đã được chấp thuận. |
| `$speckit-specify` | Hành vi cần đạt, kịch bản chấp nhận và phạm vi trong `spec.md`. |
| `$speckit-clarify` | Các quyết định cần làm rõ và ảnh hưởng của chúng lên yêu cầu. |
| `$speckit-plan` | Ranh giới kỹ thuật, phương án và nghiên cứu trong `plan.md`, `research.md` và tài liệu liên quan. |
| `$speckit-checklist` | Checklist xác nhận chất lượng tài liệu yêu cầu. Dấu đã kiểm tra ở đây chỉ phản ánh tài liệu. |
| `$speckit-tasks` | Các task nhỏ có phụ thuộc, mục tiêu học tập và tiêu chí review. |
| `$speckit-analyze` | Báo cáo điểm thiếu và mâu thuẫn giữa đặc tả, kế hoạch và task. |

Quy trình FlowEngine kết thúc ở `$speckit-analyze`. Việc chọn kiến trúc,
viết thuật toán, viết test và hoàn thành task thuộc về người phát triển.
[Quy tắc dự án](../.specify/memory/constitution.md) ·
[Quickstart chính thức](https://github.com/github/spec-kit/blob/v1.4.7/docs/quickstart.md).
