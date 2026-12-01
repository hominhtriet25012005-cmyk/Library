package com.library.service;

import com.library.payload.response.ChatMessageResponse;
import com.library.payload.response.ChatSourceResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Chỉ đọc dữ liệu công khai. Không cho AI tạo SQL hoặc truy cập bảng tài khoản/giao dịch. */
@Service
public class ChatbotCatalogService {
    private final JdbcTemplate jdbc;

    public ChatbotCatalogService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static boolean has(String text, String... words) {
        for (String word : words) if ((" " + text + " ").contains(" " + word + " ")) return true;
        return false;
    }

    @Transactional(readOnly = true)
    public ChatMessageResponse answer(String question) {
        String q = LibraryContextService.normalize(question);
        boolean quantity = has(q, "bao nhieu", "may", "tong", "so luong", "thong ke", "dem");
        if (has(q, "goi", "thanh vien") && !has(q, "cua toi", "da dang ky", "giao dich")) {
            var plans = jdbc.queryForList("""
                    SELECT title, price, currency, duration_in_days, max_books_allowed, max_days_per_book
                    FROM subscription_plans WHERE active = true ORDER BY display_order, id
                    """);
            String text = "Hiện có " + plans.size() + " gói đang mở đăng ký:\n" + plans.stream()
                    .map(p -> "• %s: %s %s; thời hạn %s ngày; tối đa %s sách cùng lúc; %s ngày/sách."
                            .formatted(p.get("title"), p.get("price"), p.get("currency"),
                                    p.get("duration_in_days"), p.get("max_books_allowed"), p.get("max_days_per_book")))
                    .collect(Collectors.joining("\n"));
            return response(text, "/user/subscriptions", "Gói thành viên");
        }
        var genres = jdbc.queryForList("SELECT id, name FROM genres WHERE active = true ORDER BY display_order, id");
        var genre = genres.stream().filter(g -> has(q, LibraryContextService.normalize(g.get("name").toString())))
                .filter(g -> !LibraryContextService.normalize(g.get("name").toString()).equals("kinh sach")
                        || has(q, "chu de kinh sach", "the loai kinh sach", "thuoc kinh sach"))
                .max(java.util.Comparator.comparingInt(g -> g.get("name").toString().length()));
        // Câu hỏi đếm theo chủ đề phải trả số đầu sách ngay, không đi qua nhánh liệt kê chi tiết.
        if (quantity && genre.isPresent()) {
            String condition = "active = true AND genre_id = ?";
            if (has(q, "con san", "san sang", "co san", "con de muon")) condition += " AND available_copies > 0";
            if (has(q, "het sach", "het ban", "khong con ban")) condition += " AND available_copies = 0";
            Long count = jdbc.queryForObject("SELECT COUNT(*) FROM books WHERE " + condition,
                    Long.class, genre.get().get("id"));
            return response("Chủ đề “" + genre.get().get("name") + "” hiện có " + count + " đầu sách.",
                    "/books", "Kho kinh sách");
        }
        if (genre.isEmpty() && has(q, "chu de", "the loai") && !has(q, "sach ve", "sach thuoc", "chu de ve", "the loai ve")) {
            return response("Kho kinh sách hiện có " + genres.size() + " chủ đề đang hoạt động:\n"
                    + genres.stream().map(g -> "• " + g.get("name")).collect(Collectors.joining("\n")),
                    "/books", "Danh mục chủ đề");
        }
        var matches = jdbc.queryForList("""
                SELECT b.id, b.genre_id, b.title, b.author, b.isbn, g.name AS genre, b.publisher,
                       b.publication_year, b.pages, b.language, b.price, b.total_copies, b.available_copies
                FROM books b LEFT JOIN genres g ON g.id = b.genre_id WHERE b.active = true ORDER BY b.id
                """).stream().filter(b -> genre.isEmpty() || java.util.Objects.equals(b.get("genre_id"), genre.get().get("id")))
                .filter(b -> !has(q, "con san", "san sang", "co san", "con de muon") || ((Number)b.get("available_copies")).longValue() > 0)
                .filter(b -> !has(q, "het sach", "het ban", "khong con ban") || ((Number)b.get("available_copies")).longValue() == 0)
                .filter(b -> has(q, LibraryContextService.normalize(b.get("title").toString()))
                        || has(q, LibraryContextService.normalize(b.get("author").toString()))
                        || (b.get("isbn") != null && has(q, LibraryContextService.normalize(b.get("isbn").toString()))))
                .toList();
        if (!matches.isEmpty()) {
            long copies = matches.stream().mapToLong(b -> ((Number) b.get("total_copies")).longValue()).sum();
            long available = matches.stream().mapToLong(b -> ((Number) b.get("available_copies")).longValue()).sum();
            String text = "Tìm thấy " + matches.size() + " đầu sách theo tên sách/tác giả/ISBN bạn nêu; "
                    + copies + " bản sách, " + available + " bản sẵn để mượn.\n"
                    + matches.stream().limit(10).map(b -> "• %s — %s; chủ đề: %s; ISBN: %s; NXB: %s; năm: %s; %s trang; giá tham chiếu: %s VND; tổng %s bản, còn %s bản."
                            .formatted(value(b,"title"),value(b,"author"),value(b,"genre"),value(b,"isbn"),
                                    value(b,"publisher"),value(b,"publication_year"),value(b,"pages"),value(b,"price"),
                                    value(b,"total_copies"),value(b,"available_copies")))
                            .collect(Collectors.joining("\n"));
            if (matches.size() > 10) text += "\nĐang hiển thị 10 kết quả đầu, không phải toàn bộ danh sách.";
            return new ChatMessageResponse(text, matches.stream().limit(10).map(b ->
                    new ChatSourceResponse(b.get("title").toString(), "/books/" + b.get("id"), ChatSourceResponse.Type.BOOK)).toList());
        }
        if (!has(q, "sach", "tac gia", "isbn", "nha xuat ban", "trang", "ban con") && genre.isEmpty()) return null;
        String condition = "b.active = true";
        var args = new java.util.ArrayList<Object>();
        if (genre.isPresent()) {
            condition += " AND b.genre_id = ?";
            args.add(genre.get().get("id"));
        }
        if (has(q, "con san", "san sang", "co san", "con de muon")) condition += " AND b.available_copies > 0";
        if (has(q, "het sach", "het ban", "khong con ban")) condition += " AND b.available_copies = 0";
        // Chỉ nhận câu tổng quát khi không có điều kiện riêng chưa hiểu được.
        String remainder = q;
        if (genre.isPresent()) remainder = remainder.replace(LibraryContextService.normalize(genre.get().get("name").toString()), "");
        remainder = remainder.replaceAll("\\b(co|tat|ca|bao|nhieu|cuon|quyen|dau|tua|sach|tai|thu|vien|nay|trong|kho|kinh|tong|so|luong|ban|sao|chu|de|the|loai|hien|gio|dang|hoat|dong|la|gi|nao|liet|ke|danh|muc|cho|toi|xem|con|san|sang|de|muon|het|khong|thong|ke|dem|may|vay|a|nhi|nhe|nha|voi|minh|xin|hoi|duoc|khong|cua|thuoc|o|hien)\\b", "").strip();
        if (quantity && remainder.isBlank()) {
            Map<String, Object> totals = jdbc.queryForMap("SELECT COUNT(*) AS titles, COALESCE(SUM(b.total_copies),0) AS copies, COALESCE(SUM(b.available_copies),0) AS available FROM books b WHERE " + condition, args.toArray());
            return response("Danh mục đang hoạt động" + (genre.isPresent() ? " thuộc chủ đề “" + genre.get().get("name") + "”" : "")
                    + ": " + totals.get("titles") + " đầu sách (tựa sách), " + totals.get("copies")
                    + " bản sách; " + totals.get("available") + " bản hiện sẵn để mượn."
                    + (has(q, "con san", "san sang", "co san", "con de muon", "het sach", "het ban", "khong con ban") ? " Số liệu đã áp dụng bộ lọc tình trạng bạn hỏi." : ""),
                    "/books", "Kho kinh sách");
        }
        if (genre.isPresent() && !quantity) {
            var rows = jdbc.queryForList("SELECT b.id, b.title, b.author, b.available_copies FROM books b WHERE "
                    + condition + " ORDER BY b.title LIMIT 10", args.toArray());
            Long total = jdbc.queryForObject("SELECT COUNT(*) FROM books b WHERE " + condition, Long.class, args.toArray());
            return new ChatMessageResponse("Chủ đề “" + genre.get().get("name") + "”: " + total
                    + " đầu sách phù hợp. Hiển thị tối đa 10 kết quả:\n" + rows.stream()
                    .map(b -> "• %s — %s; còn %s bản để mượn.".formatted(b.get("title"), b.get("author"), b.get("available_copies")))
                    .collect(Collectors.joining("\n")), rows.stream().map(b -> new ChatSourceResponse(
                            b.get("title").toString(), "/books/" + b.get("id"), ChatSourceResponse.Type.BOOK)).toList());
        }
        return null;
    }

    private Object value(Map<String, Object> row, String key) {
        return row.get(key) == null ? "chưa có dữ liệu" : row.get(key);
    }

    private ChatMessageResponse response(String text, String url, String title) {
        return new ChatMessageResponse(text, List.of(new ChatSourceResponse(title, url, ChatSourceResponse.Type.POLICY)));
    }
}
