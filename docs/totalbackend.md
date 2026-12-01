# Tổng hợp tài liệu Backend

> Tài liệu này tập hợp đường dẫn và tóm tắt các tài liệu Backend đang có trong thư mục `docs/`. Đây là bản chỉ dẫn để đọc tài liệu, không thay thế các biên bản gốc và không khẳng định toàn bộ Backend đã được nghiệm thu.

## 1. Bộ tài liệu Backend cốt lõi

Đọc nhóm này trước để nắm các giai đoạn công việc chính:

1. [BACKEND_FIX_PLAN.md](BACKEND_FIX_PLAN.md) — kế hoạch sửa Backend ban đầu: biên dịch và phụ thuộc, cấu hình/mapping, từng luồng nghiệp vụ rồi kiểm tra runtime/API. Tài liệu cũng ghi các điểm cần quyết định trước khi thay đổi schema.
2. [BE0_SECURITY_CONFIGURATION.md](BE0_SECURITY_CONFIGURATION.md) — bảo mật cấu hình và JWT: lấy secret từ biến môi trường, thời hạn token và dùng vai trò mới nhất trong database để phân quyền.
3. [BE1_BOOK_RETURN_HISTORY.md](BE1_BOOK_RETURN_HISTORY.md) — nghiệp vụ trả sách và lịch sử quá hạn: cập nhật tồn kho theo kết quả trả, lưu số ngày trễ và giữ ghi chú cũ.
4. [BE2_RESERVATION_LIFECYCLE.md](BE2_RESERVATION_LIFECYCLE.md) — vòng đời đặt giữ: xếp hàng, chuyển lượt đầu hàng sang sẵn sàng nhận, thời hạn nhận, hết hạn và giao sách.
5. [BE3_MEMBERSHIP_API.md](BE3_MEMBERSHIP_API.md) — API quản lý gói thành viên, phân trang danh sách, kiểm tra dữ liệu và các quy tắc đối với gói đã có lịch sử đăng ký.
6. [BE4_ACCOUNT_BOOKS.md](BE4_ACCOUNT_BOOKS.md) — tài khoản và sách: kiểm tra mật khẩu, không trả password trong dữ liệu phản hồi, tạo token đặt lại mật khẩu và thêm sách theo lô có transaction.
7. [BE5_TEST_INFRASTRUCTURE.md](BE5_TEST_INFRASTRUCTURE.md) — hạ tầng kiểm thử: unit test dùng H2; kiểm tra MySQL/API phải cấu hình database thử nghiệm riêng có hậu tố `_test`, tránh chạy nhầm trên database chính.

## 2. Các luồng nghiệp vụ Backend

### Mượn, đặt giữ và trả sách

- [fix-loan-return.md](fix-loan-return.md) là lộ trình LR-0 đến LR-7 cho việc chuẩn hóa yêu cầu mượn, đặt giữ, giao sách, trả sách và cập nhật quá hạn.
- [fix-returnbook.md](fix-returnbook.md) là lộ trình RB-0 đến RB-7 tập trung vào yêu cầu trả sách của người dùng, ADMIN kiểm tra sách, cập nhật tồn kho và tính phạt.
- [fix-new.md](fix-new.md) là kế hoạch rà soát rộng hơn, bao gồm cả Backend và Frontend; chỉ dùng làm tài liệu phối hợp, không phải tài liệu Backend thuần.

**Lưu ý về lịch sử:** BE1 và BE2 có nội dung được ghi rõ là kết quả của giai đoạn trước. Khi cần biết quy tắc mượn–trả hiện hành, đọc các phần LR/RB cập nhật trong `fix-loan-return.md` và `fix-returnbook.md` thay vì chỉ dựa vào phần phạm vi cũ của BE1/BE2.

### Thanh toán và thông báo

- [PAYOS.md](PAYOS.md) — cấu hình, tạo đơn, xác minh webhook, luồng thanh toán và cách chạy thử PayOS.
- [email.md](email.md) — các loại thông báo trong website và email; tài liệu chia lộ trình thành database, Backend, email outbox và giao diện.
- [superpowers/plans/2026-11-13-payos-terminal-retry.md](superpowers/plans/2026-11-13-payos-terminal-retry.md) — kế hoạch xử lý thử lại đơn PayOS.
- [superpowers/plans/2026-11-14-nt-4-email-outbox.md](superpowers/plans/2026-11-14-nt-4-email-outbox.md) — kế hoạch hộp thư gửi email phía Backend.
- [superpowers/plans/2026-11-14-nt5-frontend-notifications.md](superpowers/plans/2026-11-14-nt5-frontend-notifications.md) — phần giao diện thông báo, có liên quan Backend nhưng không phải tài liệu Backend thuần.

## 3. Tài liệu database hỗ trợ Backend

Nhóm dưới đây mô tả schema và quy tắc database để Backend ánh xạ hoặc kiểm tra. Đây là tài liệu database, không phải mô tả mã Backend:

- [DB0_DATABASE_BASELINE.md](DB0_DATABASE_BASELINE.md) — ghi nhận cấu trúc nền.
- [DB1_DATABASE_CANONICALIZATION.md](DB1_DATABASE_CANONICALIZATION.md) — thống nhất nguồn schema và cách biểu diễn cấu trúc.
- [DB2_SCHEMA_CONSTRAINTS.md](DB2_SCHEMA_CONSTRAINTS.md) — khóa, ràng buộc và tính toàn vẹn dữ liệu.
- [DB3_INDEXES_AND_PAYMENT_KEYS.md](DB3_INDEXES_AND_PAYMENT_KEYS.md) — index và khóa phục vụ thanh toán.
- [dbdatabase.md](dbdatabase.md) — ghi chú/tổng quan database.
- [STAGE4_SCHEMA_PROPOSAL.md](STAGE4_SCHEMA_PROPOSAL.md) — đề xuất schema theo một giai đoạn.

## 4. Rà soát và bằng chứng kiểm tra

Các file này giúp xem Backend đã được đối chiếu hoặc kiểm tra ở mức nào:

- [STEP6_TRACEABILITY.md](STEP6_TRACEABILITY.md) — bảng đối chiếu yêu cầu, mã nguồn, test và các phần còn mở.
- [STEP6_API_MYSQL_RESULT.md](STEP6_API_MYSQL_RESULT.md) — kết quả kiểm tra API với MySQL.
- `STEP6_GROUP1_RESULT.md`, `STEP6_GROUP2_RESULT.md` — kết quả theo nhóm chức năng.
- `STEP6A_RESULT.md` đến `STEP6F_RESULT.md`, `STEP6_LOANS_REVIEW.md`, `STEP6C_RESERVATION_REVIEW.md` — các báo cáo rà soát từng nhóm API/nghiệp vụ.
- [STEP7_FINAL_REVIEW.md](STEP7_FINAL_REVIEW.md) — review tổng thể, các vấn đề phát hiện và giới hạn bằng chứng nghiệm thu.
- [AD9_ADMIN_ACCEPTANCE.md](AD9_ADMIN_ACCEPTANCE.md) — biên bản nghiệm thu khu vực Admin, gồm phần Backend/API và các mục chưa kiểm tra live.
- [FRONTEND_BACKEND_SYNC_CONTEXT.md](FRONTEND_BACKEND_SYNC_CONTEXT.md) — đối chiếu hợp đồng Backend–Frontend; chỉ dùng khi cần theo dõi chỗ giao tiếp giữa hai phía.

**Cách hiểu kết quả:** số liệu test trong các file là kết quả tại thời điểm ghi trong từng báo cáo. Test H2, test MockMvc và test MySQL có phạm vi khác nhau; kết quả lịch sử không tự chứng minh phiên bản code hiện tại đã chạy thành công trên database chính hoặc môi trường live.

## 5. Thứ tự đọc để theo dõi toàn bộ Backend

1. Đọc `BACKEND_FIX_PLAN.md` để biết mục tiêu ban đầu.
2. Đọc lần lượt `BE0` → `BE5` để theo dõi bảo mật, các nhóm nghiệp vụ và cách kiểm thử.
3. Đọc `fix-loan-return.md` và `fix-returnbook.md` để nắm các quy tắc mượn–đặt giữ–trả được cập nhật sau các ghi chú BE ban đầu.
4. Đọc `PAYOS.md` và `email.md` nếu cần theo dõi thanh toán và thông báo.
5. Đối chiếu DB0–DB3 khi cần hiểu schema mà Backend phụ thuộc vào.
6. Kết thúc bằng `STEP6_TRACEABILITY.md`, các báo cáo STEP6 và `STEP7_FINAL_REVIEW.md` để xem bằng chứng, giới hạn kiểm tra và việc còn mở.

## 6. Phạm vi của bản tổng hợp

Thư mục `docs/` hiện lưu tài liệu theo từng giai đoạn và chủ đề, chưa gom toàn bộ lịch sử Backend vào một quyển hướng dẫn duy nhất. File này tạo lối đọc chung và dẫn tới tài liệu gốc; khi nội dung giữa các giai đoạn khác nhau, cần xem ngày cập nhật, nhãn “lịch sử” và phần “quy tắc hiện hành” ngay trong file liên quan.
