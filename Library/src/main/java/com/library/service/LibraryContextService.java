package com.library.service;

import com.library.payload.request.BookSearchRequest;
import com.library.payload.response.ChatSourceResponse;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class LibraryContextService {
    private static final Set<String> COMMON_WORDS = Set.of(
            "sach", "tim", "goi", "co", "nao", "khong", "cho", "toi", "muon",
            "cuon", "quyen", "the", "cua", "ban", "nhung", "mot", "ve", "gi",
            "duoc", "day", "hay", "moi", "nguoi", "nhu", "lam", "theo",
            "tai", "thu", "vien", "nay", "bao", "nhieu", "tat", "ca", "hien", "tong", "luong");
    private final BookService books;
    private final List<Policy> policies;
    private final org.springframework.core.env.Environment environment;

    public LibraryContextService(BookService books, org.springframework.core.env.Environment environment) throws IOException {
        this.books = books;
        this.environment = environment;
        var resource = new ClassPathResource("ai/library-knowledge-vi.md");
        try (var stream = resource.getInputStream()) {
            policies = new String(stream.readAllBytes(), StandardCharsets.UTF_8).lines()
                    .filter(line -> line.startsWith("- "))
                    .map(line -> line.substring(2).split(" \\| ", 4))
                    .map(parts -> new Policy(parts[0].split(","), parts[1], parts[2], parts[3]))
                    .toList();
        }
    }

    public Context buildContext(String question) {
        var policyContext = buildPolicyContext(question);
        if (!policyContext.sources().isEmpty()) return policyContext;
        var lines = new ArrayList<String>();
        var sources = new ArrayList<ChatSourceResponse>();
        // Không biến mọi câu hỏi chưa hiểu thành truy vấn sách theo từng từ rời rạc.
        if (normalize(question).matches(".*\\b(sach|tac gia|isbn|an pham|kinh sach)\\b.*")) {
            addBooks(question, lines, sources);
        }
        return new Context(String.join("\n", lines), List.copyOf(sources));
    }

    public Context buildPolicyContext(String question) {
        String normalized = normalize(question);
        var lines = new ArrayList<String>();
        var sources = new ArrayList<ChatSourceResponse>();
        if (normalized.matches(".*\\b(tien phat|muc phat|bi phat|boi thuong|qua han|mat sach|hu hong)\\b.*")) {
            lines.add(finePolicy());
            sources.add(new ChatSourceResponse("Mức phạt và bồi thường", "/about#muc-phat-boi-thuong", ChatSourceResponse.Type.POLICY));
        }
        for (var policy : policies) {
            if (Arrays.stream(policy.keywords()).anyMatch(keyword ->
                    (" " + normalized + " ").contains(" " + keyword + " "))) {
                if (policy.url().contains("muc-phat-boi-thuong")) continue;
                lines.add(policy.text());
                sources.add(new ChatSourceResponse(policy.title(), policy.url(), ChatSourceResponse.Type.POLICY));
            }
        }
        return new Context(String.join("\n", lines), List.copyOf(sources));
    }

    /** Toàn bộ hướng dẫn công khai cho câu hỏi diễn đạt tự do, không tìm sách ngẫu nhiên. */
    public Context publicKnowledge() {
        var text = policies.stream().map(p -> p.title() + ": " + p.text()).collect(Collectors.joining("\n"));
        return new Context(text + "\n" + finePolicy(), List.of(
                new ChatSourceResponse("Hướng dẫn và quy định", "/about", ChatSourceResponse.Type.POLICY),
                new ChatSourceResponse("Liên hệ và câu hỏi thường gặp", "/contact", ChatSourceResponse.Type.POLICY)));
    }

    private String finePolicy() {
        var format = java.text.NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"));
        long daily = environment.getProperty("app.fines.overdue-daily-rate", Long.class, 5000L);
        long fee = environment.getProperty("app.fines.loss-processing-fee", Long.class, 20000L);
        long reference = environment.getProperty("app.fines.default-reference-price", Long.class, 100000L);
        var light = environment.getProperty("app.fines.light-damage-rate", java.math.BigDecimal.class, new java.math.BigDecimal("0.25"));
        var severe = environment.getProperty("app.fines.severe-damage-rate", java.math.BigDecimal.class, new java.math.BigDecimal("0.75"));
        return "Mức phạt theo cấu hình nghiệp vụ hiện hành:\n"
                + "• Quá hạn: " + format.format(daily) + " đồng/ngày; tối đa bằng giá tham chiếu của sách.\n"
                + "• Hư hỏng nhẹ: " + format.format(light.multiply(java.math.BigDecimal.valueOf(100))) + "% giá tham chiếu.\n"
                + "• Hư hỏng nặng: " + format.format(severe.multiply(java.math.BigDecimal.valueOf(100))) + "% giá tham chiếu.\n"
                + "• Mất sách: 100% giá tham chiếu + " + format.format(fee) + " đồng phí xử lý.\n"
                + "Nếu chưa có giá tham chiếu hợp lệ, mức dự phòng là " + format.format(reference)
                + " đồng và cần quản trị viên xác nhận. Tiền quá hạn cộng với khoản bồi thường nếu đồng thời phát sinh; mức trần chỉ áp dụng tiền quá hạn. Đây không phải số tiền phạt cá nhân của bạn.";
    }

    private void addBooks(String question, List<String> lines, List<ChatSourceResponse> sources) {
        String phrase = Arrays.stream(question.split("[^\\p{L}\\p{N}]+"))
                .filter(word -> normalize(word).length() >= 2 && !COMMON_WORDS.contains(normalize(word)))
                .limit(8).collect(Collectors.joining(" "));
        if (phrase.isBlank()) return;
        var terms = new ArrayList<String>();
        terms.add(phrase);
        Arrays.stream(phrase.split(" ")).distinct().limit(4).forEach(terms::add);
        var seen = new java.util.HashSet<Long>();
        for (String term : terms.stream().distinct().toList()) {
            var filter = new BookSearchRequest();
            filter.setSearchTerm(term);
            filter.setPage(0);
            filter.setSize(5);
            for (var book : books.searchBooksWithFilters(filter).getContent()) {
                if (!Boolean.TRUE.equals(book.getActive()) || !seen.add(book.getId())) continue;
                String url = "/books/" + book.getId();
                lines.add("Sách: %s | Tác giả: %s | Thể loại: %s | Tổng bản: %s | Bản còn: %s".formatted(
                        book.getTitle(), book.getAuthor(), book.getGenreName(), book.getTotalCopies(), book.getAvailableCopies()));
                sources.add(new ChatSourceResponse(book.getTitle(), url, ChatSourceResponse.Type.BOOK));
                if (seen.size() == 5) return;
            }
        }
    }

    static String normalize(String value) {
        return Normalizer.normalize(value.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").replace('đ', 'd').replaceAll("[^a-z0-9]+", " ").strip();
    }

    private record Policy(String[] keywords, String title, String url, String text) {}
    public record Context(String text, List<ChatSourceResponse> sources) {}
}
