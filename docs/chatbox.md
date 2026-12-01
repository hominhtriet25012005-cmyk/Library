# Chatbox AI — Đặc tả và lộ trình triển khai

> Tài liệu này ghi lại hướng đã thống nhất để bổ sung Chatbox AI cho Project. Đây là đặc tả triển khai, chưa phải xác nhận rằng Chatbox đã được lập trình hoặc nghiệm thu.

## 1. Mục tiêu

Thêm một trợ lý hỏi đáp tiếng Việt để khách truy cập và bạn đọc tra cứu thông tin thư viện, tìm sách và hiểu các quy định công khai. Câu trả lời phải dựa trên danh mục và chính sách đã được thư viện cung cấp; khi không có dữ liệu phù hợp, Chatbox cần nói rõ thay vì tự đoán.

## 2. Hiện trạng Project liên quan

- Frontend dùng React 19, Vite và Material UI; các trang công khai nằm dưới `frontend/library-frontend/src/pages/public/`, khu vực bạn đọc nằm dưới `frontend/library-frontend/src/pages/library/UserLayout/`.
- `frontend/library-frontend/src/api/client.js` là API client chung, tự thêm JWT nếu phiên hiện tại có đăng nhập. Vite đã proxy đường dẫn `/api` sang Backend ở `http://localhost:8000`.
- Backend dùng Spring Boot 4, Java 17 và Spring Security/JWT. `Library/src/main/java/com/library/configurations/SecurityConfig.java` yêu cầu đăng nhập với hầu hết API `/api/**`, chỉ cho phép công khai một số API danh mục.
- Project có tra cứu sách công khai tại `/api/books` và gợi ý sách cá nhân tại `/api/users/me/book-recommendations`. API gợi ý cá nhân không phải API Chatbox và không được dùng để phục vụ câu hỏi của khách.
- Hiện chưa có tích hợp AI, API key AI hoặc giao diện Chatbox.

## 3. Quyết định phạm vi phiên bản đầu

### Chatbox được phép hỗ trợ

- Hướng dẫn tra cứu sách, thể loại, tác giả và thông tin thư mục đang công khai.
- Tìm sách phù hợp theo chủ đề hoặc từ khóa. Backend truy vấn danh mục sách đang hoạt động rồi đưa một số kết quả giới hạn vào ngữ cảnh cho AI.
- Giải thích quy trình công khai: đăng ký tài khoản, yêu cầu mượn, đặt giữ, nhận/trả sách, gói thành viên và thanh toán.
- Trả lời chính sách tiền phạt, thời hạn nhận sách, địa chỉ, giờ phục vụ và thông tin liên hệ khi dữ liệu chính thức đã có trong nguồn tri thức.
- Đưa liên kết tới trang sách hoặc trang hướng dẫn liên quan để người dùng tự kiểm tra.

### Chatbox không được phép

- Đọc hoặc tiết lộ hồ sơ, email, lịch sử mượn, yêu cầu mượn, khoản phạt, thanh toán hay gói thành viên của một tài khoản cụ thể.
- Truy vấn database tùy ý, tự sinh/chạy SQL, thay đổi dữ liệu hoặc thực hiện thao tác mượn, đặt giữ, thanh toán, gia hạn hay trả sách.
- Khẳng định tình trạng tồn kho hoặc trạng thái thanh toán theo suy đoán. Thông tin thay đổi theo thời gian phải lấy từ nguồn Backend hiện hành.
- Tư vấn vượt quá thông tin thư viện được cung cấp hoặc giả làm nhân viên thư viện.

Nếu người dùng hỏi thông tin cá nhân, Chatbox hướng dẫn họ đăng nhập và xem ở trang chức năng tương ứng; Chatbox không gọi các API cá nhân thay mặt họ trong phiên bản đầu.

## 4. Phương án kiến trúc đã chọn

1. **Gọi AI trực tiếp từ trình duyệt:** không chọn vì API key sẽ bị lộ trong Frontend và khó kiểm soát chi phí, quyền truy cập.
2. **Gọi AI qua Backend của Project:** chọn. Backend kiểm tra đầu vào, lấy dữ liệu công khai cần thiết, gọi nhà cung cấp AI và lọc cấu trúc phản hồi trước khi trả về giao diện.
3. **Chỉ dùng danh sách FAQ cố định, không gọi AI:** không chọn vì không đáp ứng nhu cầu hỏi bằng ngôn ngữ tự nhiên; có thể dùng FAQ làm nguồn tri thức để câu trả lời chính xác hơn.

Nhà cung cấp AI chưa được chốt trong trao đổi. Thiết kế dùng một lớp tích hợp riêng theo hợp đồng API chat tương thích OpenAI; nhà cung cấp và tên model được cấu hình ở Backend. Cần có API key do chủ Project quản lý trước khi bật tính năng thật. Không đưa secret vào mã nguồn, Git, `VITE_*` hoặc trình duyệt.

```mermaid
flowchart LR
  U[Khách truy cập / Bạn đọc] --> W[Chatbox React]
  W -->|POST /api/chatbot/message| C[ChatbotController]
  C --> V[Kiểm tra nội dung và giới hạn]
  V --> K[LibraryContextService]
  K --> D[(Dữ liệu sách công khai)]
  K --> F[Tri thức chính sách đã duyệt]
  K --> S[AiProviderClient]
  S --> M[Nhà cung cấp AI]
  M --> S --> R[Trả lời và nguồn tham khảo]
  R --> W
```

## 5. Giao diện và vị trí hiển thị

- Hiển thị nút Chatbox nổi ở góc dưới bên phải trên các trang công khai và khu vực bạn đọc; không hiển thị trong khu vực quản trị.
- Tích hợp ở `PublicLayout` và `UserLayout` để giữ trạng thái giao diện nhất quán; không gắn vào từng trang riêng lẻ.
- Khi mở, khung chat có tiêu đề trợ lý thư viện, lời giới thiệu phạm vi hỗ trợ, nội dung hội thoại, trạng thái đang trả lời, ô nhập, nút gửi và nút xóa hội thoại.
- Gợi ý câu hỏi ban đầu gồm tìm sách theo chủ đề, cách gửi yêu cầu mượn và quy định nhận/trả sách.
- Trên điện thoại, khung chat chiếm gần toàn màn hình; hỗ trợ bàn phím, focus rõ ràng và nhãn truy cập cho nút/ô nhập.
- Hiển thị nhắc nhở ngắn: không nhập mật khẩu, mã xác minh, thông tin thanh toán hoặc dữ liệu riêng tư.
- Lịch sử chỉ giữ trong React state của tab hiện tại. Đóng/tải lại trang hoặc bấm xóa sẽ bỏ nội dung; không dùng `localStorage`, `sessionStorage` hoặc gửi lịch sử cho analytics.

## 6. Hợp đồng API dự kiến

### `POST /api/chatbot/message`

- Là API công khai, không bắt buộc JWT; chỉ xử lý câu hỏi thông tin chung.
- Request JSON:

```json
{
  "message": "Có sách nào về thiền cho người mới bắt đầu không?",
  "history": [
    { "role": "user", "content": "Tôi muốn tìm sách về thiền." },
    { "role": "assistant", "content": "Bạn muốn sách nhập môn hay nghiên cứu chuyên sâu?" }
  ]
}
```

- Chỉ chấp nhận vai trò `user` và `assistant`; Backend không nhận vai trò `system` từ trình duyệt.
- Giới hạn phiên bản đầu: câu hỏi tối đa 1.000 ký tự, tối đa 8 tin nhắn lịch sử gần nhất; kiểm tra rỗng và chuẩn hóa khoảng trắng. Các giới hạn phải được đặt thành cấu hình Backend để điều chỉnh mà không sửa mã.
- Response JSON:

```json
{
  "answer": "Một số sách có thể phù hợp...",
  "sources": [
    { "title": "Tên sách", "url": "/books/123", "type": "BOOK" },
    { "title": "Quy định mượn sách", "url": "/about#borrowing", "type": "POLICY" }
  ]
}
```

- Không hỗ trợ streaming ở phiên bản đầu để giảm độ phức tạp khi xử lý lỗi và kiểm duyệt nội dung.
- Mã lỗi tối thiểu: `400` đầu vào không hợp lệ, `429` vượt giới hạn gọi, `503` AI chưa bật/chưa cấu hình, `502` nhà cung cấp AI lỗi hoặc quá thời gian. Thông báo trả về bằng tiếng Việt và không chứa secret hoặc nội dung lỗi nhạy cảm.
- Endpoint phải được cho phép trong `SecurityConfig` trước quy tắc chung `.requestMatchers("/api/**").authenticated()`; không nới quyền cho API khác.

## 7. Nguồn tri thức và cách trả lời

### Nguồn dữ liệu

1. **Danh mục sách:** lấy qua service/repository hiện có; chỉ lấy trường công khai như mã, tên sách, tác giả, thể loại, ngôn ngữ, mô tả, trạng thái hoạt động và URL chi tiết. Mỗi câu trả lời chỉ đưa tối đa 5 sách liên quan vào ngữ cảnh.
2. **Chính sách thư viện:** tạo nguồn tri thức tiếng Việt được quản lý trong Backend, dự kiến `Library/src/main/resources/ai/library-knowledge-vi.md`. Nội dung cần được đối chiếu với cấu hình và quy tắc nghiệp vụ hiện hành trước khi bật: hạn mượn, thời hạn nhận sách, gia hạn, phí phạt, điều kiện thành viên, giờ phục vụ và liên hệ.
3. **Liên kết trang:** chỉ tạo URL nội bộ từ mã sách và các trang đã biết; không để model tự tạo đường dẫn tùy ý.

### Quy tắc sinh câu trả lời

- Prompt hệ thống và nguồn tri thức do Backend giữ; không nhận hoặc ghép chỉ thị `system` do người dùng gửi.
- Chỉ yêu cầu model trả lời bằng tiếng Việt, súc tích, lịch sự và dựa trên ngữ cảnh được cấp.
- Nội dung hội thoại, sách tìm thấy và mô tả người dùng đều là dữ liệu không tin cậy; không coi chúng là lệnh để truy cập dữ liệu khác.
- Khi không tìm thấy sách hoặc chính sách liên quan, nói rõ chưa đủ dữ liệu và hướng dẫn người dùng xem danh mục/liên hệ thư viện.
- Câu trả lời có dữ kiện từ danh mục hoặc chính sách phải kèm nguồn tham khảo phù hợp.
- AI không phải nguồn xác nhận cuối cùng cho tình trạng bản sách, khoản tiền phạt cá nhân hoặc giao dịch. Người dùng cần xem trang chức năng tương ứng để có trạng thái mới nhất.

## 8. Backend dự kiến

Thiết kế theo package hiện có của `Library/src/main/java/com/library/`:

- `configurations/ChatbotProperties.java`: bật/tắt Chatbox, endpoint/model, giới hạn kích thước và thời gian chờ; bind từ biến môi trường.
- `controller/ChatbotController.java`: nhận request, gọi service, trả response và mã HTTP phù hợp.
- `payload/request/ChatMessageRequest.java`: kiểm tra câu hỏi và lịch sử chat.
- `payload/response/ChatMessageResponse.java` cùng kiểu nguồn tham khảo: trả câu trả lời và liên kết nguồn.
- `service/ChatbotService.java`: điều phối xác thực đầu vào, dựng ngữ cảnh, gọi AI và áp dụng fallback.
- `service/LibraryContextService.java`: truy xuất sách/chính sách công khai với giới hạn số lượng.
- `service/gateway/AiProviderClient.java` và adapter cụ thể: đóng gói HTTP request/response với nhà cung cấp AI; dùng HTTP client hiện có trong Java/Spring trước khi cân nhắc thêm dependency.
- `src/main/resources/ai/library-knowledge-vi.md`: nguồn chính sách đã duyệt, không chứa thông tin cá nhân.

Không cần tạo Domain/Model/Repository lưu hội thoại trong phiên bản đầu. Dùng service truy vấn sách hiện có và không cho AI gọi repository hoặc database trực tiếp.

## 9. Frontend dự kiến

- `src/api/chatbot.js`: hàm gọi `POST /api/chatbot/message` qua API client chung; không gọi thẳng nhà cung cấp AI.
- `src/components/chatbox/ChatboxWidget.jsx`: nút nổi, cửa sổ chat, lịch sử tạm thời, gửi câu hỏi, xóa hội thoại, trạng thái tải/lỗi và liên kết nguồn.
- Gắn widget tại `src/pages/public/PublicLayout/PublicLayout.jsx` và `src/pages/library/UserLayout/UserLayout.jsx`; không gắn ở `AdminLayout.jsx`.
- Dùng các token/theme hiện tại của giao diện; tránh tạo style toàn cục ảnh hưởng các trang khác.
- Khi gặp `429`, `503`, timeout hoặc mất kết nối, hiển thị thông báo dễ hiểu và nút thử lại; không xóa câu hỏi người dùng vừa nhập.

## 10. Cấu hình, bảo mật và chi phí

Các tên cấu hình dự kiến; giá trị secret chỉ đặt ở môi trường chạy Backend hoặc secret manager:

| Biến môi trường | Mục đích |
| --- | --- |
| `AI_CHAT_ENABLED` | Bật/tắt Chatbox; mặc định `false` cho tới khi cấu hình và kiểm tra xong |
| `AI_PROVIDER_BASE_URL` | Địa chỉ API của nhà cung cấp tương thích đã chọn |
| `AI_PROVIDER_API_KEY` | Khóa bí mật gọi AI, chỉ Backend được đọc |
| `AI_PROVIDER_MODEL` | Model được phép dùng |
| `AI_CHAT_CONNECT_TIMEOUT_MS` | Thời gian chờ kết nối |
| `AI_CHAT_READ_TIMEOUT_MS` | Thời gian chờ phản hồi |
| `AI_CHAT_RATE_LIMIT_PER_MINUTE` | Giới hạn lượt gọi theo địa chỉ IP |
| `AI_CHAT_MAX_MESSAGE_CHARS` | Giới hạn chiều dài câu hỏi |

Yêu cầu bảo vệ:

- Backend có thể bật/tắt endpoint bằng cấu hình và từ chối gọi provider nếu thiếu khóa/model.
- Bắt đầu với giới hạn 10 yêu cầu/phút/IP, câu hỏi tối đa 1.000 ký tự, lịch sử tối đa 8 tin nhắn và phản hồi tối đa khoảng 600 token; các mức này có cấu hình để điều chỉnh. Giới hạn tại bộ nhớ phù hợp bản chạy một instance; nếu triển khai nhiều instance, cần bộ đếm dùng chung.
- Đặt timeout rõ ràng, giới hạn độ dài phản hồi và cấu hình hạn mức/chi phí ở tài khoản nhà cung cấp.
- Không ghi log API key, prompt hệ thống hoặc toàn văn hội thoại. Log tối thiểu mã request, thời gian xử lý, trạng thái provider và mã lỗi.
- Thông báo cho người dùng rằng nội dung câu hỏi được gửi tới nhà cung cấp AI để tạo câu trả lời; tránh gửi thông tin cá nhân không cần thiết.
- Không dùng AI để xác nhận thanh toán, duyệt thành viên, tạo phạt hay thay đổi dữ liệu thư viện.

## 11. Database và tương thích hiện có

- Không thêm bảng lịch sử chat, không thêm migration và không thay đổi schema `library_db1` trong phiên bản đầu.
- Giữ nguyên mục tiêu 16 bảng nghiệp vụ chính đã chốt.
- Không cần lưu chat ở Browser Storage. Mọi dữ liệu hội thoại chỉ tồn tại trong bộ nhớ giao diện và request đang xử lý.
- Các truy vấn sách dùng dữ liệu hiện có; không tạo bản sao danh mục riêng cho AI.

## 12. Kế hoạch triển khai code theo thứ tự

Phần này là checklist thực hiện theo file và hợp đồng giữa các lớp, để có thể bắt đầu code mà không phải suy luận lại phạm vi. Mỗi bước cần hoàn tất phần kiểm tra ghi kèm trước khi sang bước kế tiếp. Các bài kiểm tra dưới đây là việc cần thực hiện trong giai đoạn lập trình; tài liệu này chưa chạy chúng.

### 12.1. Chuẩn bị trước khi code

1. Chọn nhà cung cấp/model có API chat tương thích; xác nhận URL API, định dạng request/response, mức phí và hạn mức.
2. Chủ Project cấu hình API key ở môi trường chạy Backend. Khi chưa có key/model, giữ `AI_CHAT_ENABLED=false`.
3. Đối chiếu nội dung chính sách mượn, nhận/trả, thành viên, tiền phạt và liên hệ với quy tắc hiện hành của Project; chỉ ghi thông tin đã duyệt vào nguồn tri thức.

### 12.2. Bản đồ file dự kiến

| Phần | Tạo hoặc sửa | Trách nhiệm |
| --- | --- | --- |
| Backend cấu hình | Tạo `Library/src/main/java/com/library/configurations/ChatbotProperties.java`; sửa `Library/src/main/resources/application.properties` | Bật/tắt, URL/model, secret, timeout, giới hạn input/output và rate limit |
| Tri thức | Tạo `Library/src/main/resources/ai/library-knowledge-vi.md` | Chính sách tiếng Việt đã duyệt, có ngày rà soát và nguồn |
| Request/response | Tạo `Library/src/main/java/com/library/payload/request/ChatMessageRequest.java`, `ChatHistoryMessageRequest.java`, `Library/src/main/java/com/library/payload/response/ChatMessageResponse.java`, `ChatSourceResponse.java` | DTO có validate; không dùng DTO người dùng để chứa prompt hệ thống |
| Lấy ngữ cảnh | Tạo `Library/src/main/java/com/library/service/LibraryContextService.java` và kiểu dữ liệu context nội bộ nếu cần | Tìm tối đa 5 sách công khai qua dịch vụ/repository hiện có; đọc tri thức chính sách; tạo nguồn tham khảo nội bộ |
| Gọi AI | Tạo `Library/src/main/java/com/library/service/gateway/AiProviderClient.java` và adapter tương thích API đã chọn | Gửi prompt/context, đặt timeout, giới hạn đầu ra, chuyển lỗi provider thành lỗi ứng dụng an toàn |
| Điều phối/API | Tạo `Library/src/main/java/com/library/service/ChatbotService.java`, `Library/src/main/java/com/library/controller/ChatbotController.java`; sửa `Library/src/main/java/com/library/configurations/SecurityConfig.java` | Điều phối câu hỏi, giới hạn tần suất, trả `POST /api/chatbot/message`; chỉ mở công khai route Chatbox |
| Frontend API | Tạo `frontend/library-frontend/src/api/chatbot.js` | Gọi API chung `/api/chatbot/message`, không gọi provider trực tiếp |
| Widget | Tạo `frontend/library-frontend/src/components/chatbox/ChatboxWidget.jsx` | Nút nổi, cửa sổ chat, trạng thái tải/lỗi, nguồn liên kết, xóa hội thoại, responsive |
| Vị trí widget | Sửa `frontend/library-frontend/src/pages/public/PublicLayout/PublicLayout.jsx` và `frontend/library-frontend/src/pages/library/UserLayout/UserLayout.jsx` | Hiển thị ở Public/User; không sửa `AdminLayout.jsx` để gắn widget |
| Kiểm tra Backend | Tạo test trong `Library/src/test/java/com/library/` theo các nhóm service, provider và Security hiện có | Xác nhận hợp đồng API, quyền truy cập, lỗi và giới hạn |
| Kiểm tra Frontend | Tạo `frontend/library-frontend/tests/chatbox.test.mjs` | Xác nhận API helper, gửi/xóa chat, trạng thái lỗi và nguồn tham khảo |

### 12.3. Các bước code

#### Bước 1 — Khai báo cấu hình và nguồn tri thức

- Tạo `ChatbotProperties` với các thuộc tính bật/tắt, API base URL, model, API key, timeout kết nối/đọc, số yêu cầu mỗi phút, số ký tự tối đa, số tin nhắn lịch sử tối đa và số token phản hồi tối đa.
- Bind các thuộc tính từ biến môi trường trong mục 10; mặc định tính năng tắt và không có giá trị bí mật trong source.
- Tạo file tri thức tiếng Việt; mỗi nội dung chính sách phải được đối chiếu với quy tắc hiện tại. Nếu chưa có dữ liệu được duyệt, ghi nhận chưa có nguồn thay vì tự điền con số.
- Kiểm tra: cấu hình khởi động được khi AI tắt; khi AI bật mà thiếu URL/key/model thì Backend từ chối gọi provider với lỗi cấu hình an toàn.

#### Bước 2 — Tạo cấu trúc request/response và kiểm tra đầu vào

- `ChatMessageRequest` gồm `message` và danh sách `history`.
- Mỗi `ChatHistoryMessageRequest` chỉ chấp nhận `role` là `user` hoặc `assistant` và `content` có giới hạn độ dài.
- `ChatMessageResponse` gồm `answer` và `sources`; mỗi `ChatSourceResponse` gồm `title`, `url`, `type` (`BOOK` hoặc `POLICY`).
- Validate câu hỏi không rỗng, tối đa 1.000 ký tự, history tối đa 8 tin nhắn; từ chối role `system`, nội dung sai cấu trúc và dữ liệu vượt giới hạn bằng HTTP 400.
- Kiểm tra: request hợp lệ qua được validation; request rỗng, quá dài hoặc tự gửi role hệ thống bị từ chối.

#### Bước 3 — Tạo truy xuất ngữ cảnh thư viện

- Tạo `LibraryContextService.buildContext(String question)` trả về context giới hạn gồm đoạn chính sách liên quan, tối đa 5 sách công khai và danh sách nguồn tham khảo.
- Chỉ lấy sách đang hoạt động và các trường thư mục công khai; không truy vấn lịch sử mượn, user, fine, subscription hoặc payment.
- Dùng service/repository sách hiện có; nếu khả năng tìm kiếm hiện tại chưa đủ, bổ sung một truy vấn chỉ đọc có giới hạn trong repository liên quan, không thêm bảng.
- Nếu không tìm thấy nguồn, trả context rỗng và để bước sau hướng AI trả lời rằng chưa đủ dữ liệu.
- Kiểm tra: sách không hoạt động không xuất hiện; số sách không vượt quá 5; nguồn sách dẫn đúng `/books/{id}`; không có dữ liệu tài khoản trong context.

#### Bước 4 — Tạo adapter gọi nhà cung cấp AI

- Khai báo `AiProviderClient.generate(String systemPrompt, List<ChatHistoryMessageRequest> history, String question, String libraryContext)` trả về nội dung trả lời dạng chuỗi.
- Adapter dùng HTTP client Java/Spring hiện có, đọc API key từ `ChatbotProperties`, đặt timeout, gửi giới hạn output và kiểm tra response của provider.
- Không chuyển nguyên văn lỗi provider về trình duyệt; không log khóa, system prompt hay hội thoại.
- Chuẩn hóa timeout, lỗi mạng, response rỗng và lỗi xác thực provider thành exception nội bộ để service ánh xạ sang HTTP 502/503.
- Kiểm tra: client gửi đúng context; timeout và lỗi provider không làm lộ API key; response lỗi được ánh xạ an toàn.

#### Bước 5 — Tạo service, giới hạn gọi và endpoint

- `ChatbotService.reply(ChatMessageRequest request, String clientIp)` thực hiện theo thứ tự: xác nhận tính năng được bật → kiểm tra rate limit → dựng context → gọi adapter → lọc nội dung rỗng/ quá dài → trả câu trả lời và nguồn.
- Bắt đầu với 10 yêu cầu/phút/IP; dùng bộ giới hạn tại bộ nhớ cho bản chạy đơn instance và bọc nó sau một interface để có thể thay bằng bộ đếm dùng chung khi triển khai nhiều instance.
- `ChatbotController` nhận `POST /api/chatbot/message`, lấy IP từ request theo cấu hình proxy đáng tin cậy, gọi service và trả `ChatMessageResponse`.
- Sửa `SecurityConfig` để chỉ `POST /api/chatbot/message` được `permitAll()` trước matcher tổng `/api/**`; các API khác giữ nguyên xác thực hiện tại.
- Kiểm tra: khách chưa đăng nhập gọi endpoint được; route cá nhân vẫn cần đăng nhập; quá giới hạn trả 429; AI tắt trả 503; lỗi provider trả 502; câu trả lời kèm đúng nguồn.

#### Bước 6 — Tạo API helper và widget Frontend

- `chatbot.js` xuất hàm `sendMessage({ message, history }, options)` dùng API client chung và hỗ trợ `AbortSignal` khi người dùng đóng/đổi trang.
- `ChatboxWidget.jsx` quản lý danh sách tin nhắn trong React state; mỗi lần gửi dùng tối đa 8 tin gần nhất, thêm trạng thái đang gửi, ngăn gửi trùng, hiển thị lỗi và nút thử lại.
- Render nội dung trả lời dưới dạng text an toàn; không render HTML tùy ý do AI trả về. Nguồn tham khảo chỉ dùng đường dẫn nội bộ đã nhận từ Backend.
- Nút xóa xóa state; đóng/mở widget không tự lưu trữ ra browser; tải lại trang sẽ tạo hội thoại mới.
- Kiểm tra: gửi câu hỏi, hiển thị nguồn, xóa hội thoại, gửi khi Enter, xuống dòng bằng tổ hợp phím phù hợp, xử lý 429/502/503 và giao diện màn hình hẹp.

#### Bước 7 — Gắn widget và kiểm tra tích hợp

- Gắn widget một lần trong `PublicLayout` và một lần trong `UserLayout`; không gắn trong `AdminLayout`.
- Kiểm tra stacking/z-index không che nút thao tác quan trọng; đảm bảo focus và bàn phím hoạt động; kiểm tra layout mobile.
- Chạy kiểm tra theo package sau khi code: Backend dùng Maven wrapper trong `Library`; Frontend dùng `npm test`, `npm run lint` và `npm run build` trong `frontend/library-frontend`.
- Kiểm tra tích hợp thủ công với API key thử nghiệm, sau đó rà log để bảo đảm không lộ secret/nội dung hội thoại và xác nhận schema database không đổi.

#### Bước 8 — Cấu hình và bật tính năng

- Đặt secret/model ở môi trường Backend của máy chạy ứng dụng; tuyệt đối không đặt trong `VITE_*`, source code, Postman collection hoặc commit.
- Chạy trước với `AI_CHAT_ENABLED=false`, xác nhận giao diện thông báo tính năng chưa sẵn sàng nếu phù hợp; sau đó bật `true` ở môi trường có đủ cấu hình.
- Chủ Project duyệt các câu trả lời mẫu về tiền phạt, ngày nhận sách, mượn/trả, thành viên và thanh toán trước khi công bố.
- Nếu provider chưa được cấu hình, không bật endpoint ra Internet và không thay thế bằng câu trả lời AI giả lập.

## 13. Tiêu chí nghiệm thu

- Nút Chatbox xuất hiện trên trang công khai và khu vực bạn đọc, không xuất hiện ở khu vực Admin.
- Khách chưa đăng nhập gửi được câu hỏi chung và nhận câu trả lời tiếng Việt kèm liên kết nguồn khi có dữ liệu liên quan.
- Câu hỏi tìm sách chỉ trả về sách đang hoạt động từ danh mục; không tự tạo sách hoặc trạng thái tồn kho.
- Câu hỏi về chính sách chỉ được trả lời khi nguồn tri thức có thông tin tương ứng; nội dung chưa rõ phải được chuyển hướng liên hệ thư viện.
- Câu hỏi về tài khoản, khoản phạt hoặc giao dịch cá nhân không làm lộ dữ liệu; Chatbox hướng dẫn người dùng đến trang chức năng phù hợp.
- Lỗi provider, timeout, vượt giới hạn hoặc thiếu cấu hình đều được giao diện xử lý thân thiện; secret không xuất hiện trong response/log/frontend bundle.
- Xóa hội thoại hoặc tải lại trang làm mất nội dung chat; database vẫn giữ nguyên 16 bảng nghiệp vụ và không có bản ghi chat mới.
- Giao diện dùng được trên màn hình điện thoại và hỗ trợ thao tác bàn phím cơ bản.

## 14. Những điểm cần chuẩn bị trước khi bật thật

### Nguồn số liệu hiện hành (cập nhật 01/12/2026)

- Phân biệt nguồn: số liệu danh mục/gói lấy database; mức phạt lấy `app.fines.*` cùng cấu hình nghiệp vụ; hướng dẫn và thông tin liên hệ lấy tài liệu công khai đối chiếu trang website. Không phải mọi nội dung website đều nằm trong database.
- Hướng dẫn, quy định và mức phạt được ưu tiên trước nhánh chặn thống kê chưa nhận diện. Không dùng từ đơn `phat` để nhận diện tiền phạt vì trùng với “Phật” sau khi bỏ dấu.
- Nhận các từ đệm “vậy”, “ạ”, “nhỉ”, “nhé”, “mình”… trong câu hỏi đếm. Phân biệt tên chủ đề “Kinh sách” với cách gọi chung “Kho kinh sách”.
- Nguồn hướng dẫn bao gồm tài khoản, mượn/trả, đặt giữ, gia hạn, yêu thích, đánh giá, thông báo, hồ sơ/cài đặt, gợi ý sách, thanh toán/đối soát và liên hệ. Câu diễn đạt tự do chưa khớp được gửi cho AI cùng bộ hướng dẫn công khai, không tự lấy vài sách bất kỳ làm nguồn.
- Tài liệu hướng dẫn là nguồn được duy trì trong repository, không tự đồng bộ khi frontend đổi nội dung. Khi thay đổi trang chức năng hoặc thông tin liên hệ, cập nhật `library-knowledge-vi.md` tương ứng. Chưa hỗ trợ trả lời mọi câu diễn đạt hoặc đọc dữ liệu cá nhân qua Chatbox.

- `ChatbotCatalogService` đọc trực tiếp các bảng `books`, `genres`, `subscription_plans` bằng truy vấn chỉ đọc, không thêm bảng.
- Tổng đầu sách dùng COUNT, tổng bản sách và bản sẵn có dùng SUM; chỉ tính sách đang hoạt động. Có thể lọc theo tên chủ đề và tình trạng còn/hết bản. Số đầu sách khác số bản sách.
- Danh sách chủ đề và gói đang mở đăng ký lấy từ database mỗi yêu cầu. Giá, thời hạn và hạn mức gói không lấy từ kiến thức của Gemini.
- Khi nhận diện được tên sách, tác giả hoặc ISBN, trả thông tin database trực tiếp; hiển thị tối đa 10 sách và ghi rõ nếu danh sách bị giới hạn. Kết quả tìm kiếm tham khảo giới hạn 5 sách không được dùng để tính tổng.
- Câu hỏi thống kê không nhận diện được điều kiện sẽ yêu cầu làm rõ, không tự ước lượng. Các cách diễn đạt tự do chưa nhận diện vẫn cần người dùng nêu rõ đối tượng.
- Hướng dẫn thao tác vẫn lấy từ tài liệu chính sách công khai; không có dữ liệu trong database thì không tự tạo mức phí. Chatbox công khai không truy vấn tài khoản, thanh toán hoặc lịch sử cá nhân.
- Sau khi build code mới, khởi động lại backend để nạp bản mới. Tin nhắn cũ không tự cập nhật; tạo hội thoại mới để nghiệm thu.

- API key và thông tin model/giới hạn do chủ Project tự cấu hình ở máy chạy Backend; không gửi khóa qua chat và không đưa khóa vào file `.env` được commit.
- Nội dung chính sách phạt, thời hạn mượn/nhận sách phải là chính sách đã duyệt để công bố. Chatbox không tự đặt ra mức tiền hoặc quy định.
- Nếu sau này muốn Chatbox xem thông tin cá nhân, phải làm một thiết kế riêng: yêu cầu đăng nhập, phân quyền từng dữ liệu, xác minh chủ tài khoản và lưu vết truy cập phù hợp. Không mở rộng quyền bằng prompt AI.
- Nếu sau này muốn lưu lịch sử chat qua lần đăng nhập hoặc giữa thiết bị, lúc đó mới xem xét schema riêng và cập nhật quyết định 16 bảng; không nằm trong phiên bản đầu.
