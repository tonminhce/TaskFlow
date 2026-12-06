# SPEC-001 review notes

Cập nhật: 2026-12-04. Verdict gần nhất: T001 APPROVED WITH MINOR COMMENTS, T002 APPROVED WITH MINOR COMMENTS (chưa tick).

## Trạng thái

| Task | Code | Test | Tài liệu | Tick |
| --- | --- | --- | --- | --- |
| T001 | Xong | 19 test (`BoundedFifoQueueTest`) | Javadoc class đã có | Đã tick |
| T002 | `put`, `take`, `offer`/`poll` có `signal` | 98 test (`BoundedFifoQueueBlockingTest`) | Còn thiếu | Chưa |

Chạy test: `./mvnw -pl flow-concurrency -am test`. Hiện 118 test pass.

## Review T002 (2026-12-05)

Lệnh: `./mvnw -pl flow-concurrency -am test`. Kết quả: 118 test pass (98 + 19 + 1). Code đúng: điều kiện, chờ và đổi trạng thái nằm trong cùng một lần giữ lock, có `while` quanh `await()`, hai `Condition` riêng nên `signal` đủ, `null` bị từ chối trước khi chờ.

| # | Mức | Loại | Vị trí | Nội dung |
| --- | --- | --- | --- | --- |
| 1 | MINOR | Lỗi đã xác nhận | `BoundedFifoQueue.java:15-16` | Javadoc class còn ghi "T002 adds separate waiting operations" (thì tương lai). |
| 2 | MINOR | Lỗi đã xác nhận | `BoundedFifoQueue.java:116-120` | Comment tiếng Việt lơ lửng trên `put`. `put`/`take` chưa có Javadoc. |
| 3 | MINOR | Thiếu sót đã xác nhận | Mục Thread safety | Chưa trả lời "What shared state exists? What must be atomic when several awakened callers try to proceed?". |
| 4 | SUGGESTION | Rủi ro tiềm ẩn | `put`/`take` | Wake-up bị nuốt khi thread được `signal` bị interrupt trước khi lấy lại lock (thuộc T003). |
| 5 | SUGGESTION | Ưu tiên | Task T002 | Mục Reproduce (biến thể một condition dùng chung với `signal()`) và Evaluate (so với `LinkedBlockingQueue`) chưa ghi nhận. |

Gợi ý cho #3: hai caller cùng được đánh thức thì điều gì xảy ra khi người thứ nhất đã lấy mất slot? Đó là lý do cần `while`.

Interleaving cho #4: C1 và C2 cùng chờ ở `notEmpty`. P `put` rồi `signal` C1. C1 bị interrupt và ném `InterruptedException` khi lấy lại lock. C2 ngủ tiếp dù queue có item. Test: interrupt đúng lúc đó rồi kiểm tra C2 vẫn nhận được item.

Verdict: **APPROVED WITH MINOR COMMENTS**. Chưa tick T002 (maintainer tự tick).

## Việc còn lại cho tối nay

### T002: tài liệu (MINOR, cần để đóng task)

- [ ] Xóa comment tiếng Việt lơ lửng ở trên `put` trong `BoundedFifoQueue.java`, thay bằng Javadoc.
- [ ] Javadoc `put`: chờ khi đầy, ném `InterruptedException`, `null` bị từ chối trước khi chờ, không đổi queue khi lỗi.
- [ ] Javadoc `take`: chờ khi rỗng, ném `InterruptedException`.
- [ ] Sửa Javadoc class: bỏ câu "T002 adds separate waiting operations" (thì tương lai), ghi `put`/`take` đã có.
- [ ] Mục Thread safety: liệt kê trạng thái chung (`items`, `capacity` cố định), nói `lock` bảo vệ mọi truy cập, `notFull`/`notEmpty` và ai báo cho ai (`put` và `offer` báo `notEmpty`, `take` và `poll` báo `notFull`).
- [ ] Ghi rõ cái gì phải nguyên tử: kiểm tra điều kiện, chờ và đổi trạng thái nằm trong cùng một lần giữ lock.
- [ ] Ghi vì sao dùng `while` quanh `await()` (spurious wakeup và bị thread khác cướp chỗ).
- [ ] Ghi vì sao `signal` đủ thay vì `signalAll` (hai `Condition` riêng, mỗi lần đổi trạng thái giải phóng đúng một slot hoặc một item).
- [ ] Trả lời câu hỏi của task: "What shared state exists? What must be atomic when several awakened callers try to proceed?"
- [ ] Sau đó tick T002 (cả dòng task lẫn checklist) khi bạn thấy đủ.

### Làm khi tới T003

- [ ] `signal` có thể bị nuốt nếu thread được đánh thức bị interrupt trước khi lấy lại lock. Cần quyết định xử lý thế nào (ví dụ báo tiếp cho thread khác).
- [ ] `lockInterruptibly()` đã có ở `put`/`take`. `offer`/`poll`/`size` dùng `lock.lock()` không ném `InterruptedException`: kiểm tra có khớp FR-003 không.
- [ ] Viết test cho trường hợp thread bị interrupt khi đang chờ, và interrupt đến cùng lúc với transfer.

### T001: ghi chú MINOR còn mở (tùy chọn)

- [ ] Cam kết "queue không gọi `equals`/`hashCode` trên item" chưa có test. Gợi ý: một item có `equals`/`hashCode` ném lỗi, rồi offer và poll.
- [ ] Giới hạn capacity rất lớn: hiện `ArrayDeque` không cấp phát trước nên không còn OOM lúc tạo (đã xử lý).

### Phong cách

- [ ] `void put (E item)` và `while(` đã được format lại, kiểm tra các chỗ còn lại cho nhất quán.
- [ ] Chuyển file về LF: `git config core.autocrlf input` (cảnh báo LF thành CRLF khi commit).

## Ghi chú về test đa luồng

- Mỗi lần chờ trong test có giới hạn 10 giây (`TIMEOUT_MILLIS`), thread tạo ra là daemon nên bug không làm treo JVM.
- Test dùng `Thread.getState() == WAITING` để chắc thread đã ngủ trước khi đổi trạng thái, không dùng `sleep` cố định.
- Đừng gọi `put`/`take` thẳng trên thread của test ở chỗ phụ thuộc việc đánh thức. Dùng `putAsync`/`takeAsync` rồi `join()` để có timeout.
- Đã kiểm chứng test bắt được các lỗi: `while` đổi thành `if` (trong `put` và `take`), thiếu `signal` ở `offer` và `take`, `put` không chờ khi đầy.
- Giới hạn bằng chứng: test chỉ chứng minh các lịch chạy mà nó ép được. Ghi rõ điều này cho T010.

## Thứ tự làm tiếp

1. Viết Javadoc và tài liệu T002 (mục trên), tick T002.
2. T011 (lab mới, 2026-12-05): tái hiện lost update và lỗi visibility do JIT hoisting trước khi làm T003.
3. T003: interrupt và visibility (happens-before giữa producer và consumer), rồi T012 (JCStress).
4. T004: thread pool với worker tái dùng.

Thứ tự đầy đủ: T002 → T011 → T003 → T012 → T004 → T005 → T006 → T013 → T007 → T008 → T009 → T014 → T010.
