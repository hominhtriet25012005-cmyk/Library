# Tổng hợp tài liệu Frontend

> Tài liệu này làm mục lục cho các ghi chú Frontend hiện có trong `docs/`, giúp theo dõi quá trình đồng bộ chức năng, rà soát giao diện và kiểm tra. Đây là bản dẫn đường tới tài liệu gốc; không phải xác nhận rằng trạng thái kiểm thử trong các báo cáo cũ vẫn đúng với mã nguồn hiện tại.

## 1. Tài liệu Frontend trọng tâm

### Đồng bộ Frontend với Backend

[FRONTEND_BACKEND_SYNC_CONTEXT.md](FRONTEND_BACKEND_SYNC_CONTEXT.md) là tài liệu theo dõi lộ trình Frontend rõ nhất. Các giai đoạn được ghi trong tài liệu:

1. **FE-SYNC-0 — Baseline và hợp đồng test:** chốt những khác biệt Frontend–Backend trước khi sửa.
2. **FE-SYNC-1 — Sách và ISBN:** đồng bộ biểu mẫu và xử lý ISBN không bắt buộc.
3. **FE-SYNC-2 — Đặt giữ:** chỉ cho ADMIN giao yêu cầu đủ điều kiện, đồng bộ trạng thái với Backend.
4. **FE-SYNC-3 — Trả sách:** gửi ghi chú trả, nhắc người dùng mô tả sách mất/hỏng.
5. **FE-SYNC-4 — Gói thành viên:** đồng bộ thao tác quản lý gói với API và quy tắc Backend.
6. **FE-SYNC-5 — Tài khoản:** đồng bộ kiểm tra mật khẩu, xử lý phiên đăng nhập và lỗi API.
7. **FE-SYNC-6 — Nghiệm thu:** tổng hợp test/lint/build và các bước tích hợp cần chạy khi runtime sẵn sàng.

Tài liệu này ghi các giai đoạn trên là hoàn tất tại thời điểm lập báo cáo. Kết quả test và checklist live phải được hiểu theo ngày ghi trong tài liệu.

### Audit Frontend và UI/UX

[superpowers.md](superpowers.md) là nhật ký audit toàn dự án, không riêng Frontend. Các phần liên quan trực tiếp:

- **Mục 11.4:** kiểm kê cấu trúc Frontend.
- **Mục 14 — AUD-3:** rà soát route Public/Auth/USER/ADMIN, API client, trạng thái tải/lỗi, cài đặt và test; ghi nhận các phát hiện `AUD3-FE-01` đến `AUD3-FE-09`.
- **Mục 16 — AUD-5:** rà soát UI/UX, khả năng truy cập và responsive.
- **Mục 17 — AUD-6:** kết quả kiểm chứng kỹ thuật Frontend.
- **Mục 18 — AUD-7:** tổng hợp phát hiện, trạng thái xử lý và lộ trình tiếp theo.

## 2. Tính năng Frontend có tài liệu triển khai riêng

- [email.md](email.md), mục **NT-5 — Frontend USER/ADMIN**, mô tả giao diện chuông thông báo và trang cài đặt email dựa trên dữ liệu Backend.
- [Kế hoạch NT-5](superpowers/plans/2026-11-14-nt5-frontend-notifications.md) ghi các phần dự kiến/thay đổi của giao diện thông báo, trạng thái tải/lỗi, đánh dấu đã đọc và tùy chọn email.

## 3. Tài liệu phối hợp nhiều phần của hệ thống

Các tài liệu sau có nội dung Frontend hữu ích nhưng còn bao gồm Backend, database hoặc nghiệp vụ chung:

- [fix-new.md](fix-new.md) — kế hoạch rà soát và khắc phục Frontend + Backend, gồm các giai đoạn giao diện USER, ADMIN và nghiệm thu tích hợp.
- [PAYOS.md](PAYOS.md) — phần Frontend hiển thị QR/link thanh toán, đọc trạng thái và quay lại ứng dụng; phần xử lý đơn và webhook nằm ở Backend.
- [GOOGLE_OAUTH_REMOVAL_PLAN.md](GOOGLE_OAUTH_REMOVAL_PLAN.md) — kế hoạch xác thực Google trên Frontend, Backend và database.
- [AD9_ADMIN_ACCEPTANCE.md](AD9_ADMIN_ACCEPTANCE.md) — nghiệm thu khu vực ADMIN, có ghi kết quả test/build Frontend và giới hạn kiểm tra trực tiếp trên trình duyệt.
- Các file `STEP6*.md` và [STEP6_TRACEABILITY.md](STEP6_TRACEABILITY.md) chủ yếu là hồ sơ API/backend, nhưng có chứa kết quả hoặc hợp đồng giao diện liên quan.
- [Library_Management_System_VI.md](Library_Management_System_VI.md) là tài liệu đặc tả toàn hệ thống; có thông tin API và nghiệp vụ để Frontend tham chiếu, không phải nhật ký tiến độ Frontend.

## 4. Những điểm Frontend được audit

Trong `superpowers.md`, nhóm phát hiện Frontend tập trung vào các chủ đề sau:

- xử lý phiên đăng nhập khi API lỗi tạm thời;
- cài đặt thông báo và email;
- bảo vệ lựa chọn đánh giá ẩn danh;
- xóa dữ liệu chi tiết sách cũ khi chuyển sang sách khác;
- lấy số liệu và điều kiện thao tác từ dữ liệu đầy đủ;
- tăng kiểm thử trên component/route/form thực tế;
- phân trang dữ liệu lớn;
- thống nhất theme và cài đặt;
- tránh lặp logic giữa các trang chi tiết sách.

Đây là danh mục audit tại thời điểm ghi nhận. Mục 18 có cập nhật một số trạng thái xử lý sau audit; cần xem chính mục đó thay vì coi mọi phát hiện ở mục 14 vẫn còn nguyên.

## 5. Cách đọc kết quả kiểm thử

Các tài liệu ghi nhận những mốc khác nhau:

- `FRONTEND_BACKEND_SYNC_CONTEXT.md` ghi 104/104 test đạt, lint/build đạt tại mốc nghiệm thu mã; các bước tích hợp live vẫn chờ bật runtime.
- `superpowers.md`, kết quả AUD-6/AUD-7 sau đó ghi 111/111 test đạt, production build thành công có cảnh báo, lint còn lỗi; Frontend chưa được kiểm tra bằng trình duyệt/E2E ở mốc đó.
- AUD-7 ghi `AUD3-FE-01` đã được sửa trong source nhưng vẫn cần kiểm chứng runtime; một số mục Frontend khác được đánh dấu còn mở tại thời điểm báo cáo.

Không cộng các con số test ở những thời điểm khác nhau thành một kết quả chung. Đây là bằng chứng lịch sử; muốn xác nhận tình trạng hiện tại cần chạy lại đúng lệnh và kiểm tra trên đúng phiên bản code.

## 6. Thứ tự đọc để theo dõi Frontend

1. Đọc `FRONTEND_BACKEND_SYNC_CONTEXT.md` để nắm lộ trình FE-SYNC-0 đến FE-SYNC-6.
2. Đọc mục 11.4, 14, 16, 17 và 18 trong `superpowers.md` để theo dõi kiểm kê, audit, UI/UX, kiểm chứng và trạng thái xử lý.
3. Đọc `email.md` mục NT-5 và kế hoạch NT-5 nếu cần theo dõi thông báo/cài đặt email.
4. Đọc `PAYOS.md`, `GOOGLE_OAUTH_REMOVAL_PLAN.md` hoặc `fix-new.md` theo tính năng cần tìm hiểu.
5. Dùng `AD9_ADMIN_ACCEPTANCE.md` và các báo cáo STEP6 để xem giới hạn nghiệm thu theo từng đợt.

## 7. Phạm vi của bản tổng hợp

Thư mục `docs/` chưa có một quyển nhật ký chỉ dành riêng cho toàn bộ Frontend. File này sắp xếp các tài liệu hiện có theo mục đích và thời điểm; nội dung chi tiết cùng bằng chứng vẫn nằm trong từng file nguồn được liên kết ở trên.
