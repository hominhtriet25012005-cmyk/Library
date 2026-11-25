import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { Alert, Box, Button, CircularProgress, Paper, Typography } from "@mui/material";
import RecommendRoundedIcon from "@mui/icons-material/RecommendRounded";
import MenuBookRoundedIcon from "@mui/icons-material/MenuBookRounded";
import { EmptyState } from "../../../components/common";
import { booksApi } from "../../../api/books";

const Cover = ({ book }) => {
  const [failed, setFailed] = useState(false);
  return <Box sx={{ height: 190, bgcolor: "#EBF1EE", display: "flex", alignItems: "center", justifyContent: "center" }}>
    {book.coverImageUrl && !failed ? <Box component="img" src={book.coverImageUrl}
      alt={`Bìa sách ${book.title}`} loading="lazy" onError={() => setFailed(true)}
      sx={{ width: "100%", height: "100%", objectFit: "contain" }} />
      : <MenuBookRoundedIcon sx={{ fontSize: 48, color: "primary.main" }} />}
  </Box>;
};

const Recommandation = () => {
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [reload, setReload] = useState(0);
  useEffect(() => {
    const controller = new AbortController();
    setLoading(true);
    setError("");
    booksApi.recommendations({ signal: controller.signal })
      .then((data) => { if (!controller.signal.aborted) setItems(data); })
      .catch((err) => { if (!controller.signal.aborted) setError(err.message || "Không thể tải sách gợi ý."); })
      .finally(() => { if (!controller.signal.aborted) setLoading(false); });
    return () => controller.abort();
  }, [reload]);
  return (
    <Box sx={{ p: { xs: 2.5, sm: 3.5 } }}>
      <Typography variant="h6" sx={{ fontWeight: 750, mb: 1 }}>Gợi ý sách dành cho bạn</Typography>
      <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
        Khám phá sách cùng thể loại bạn đã mượn, yêu thích và những cuốn mới bổ sung.
      </Typography>
      {loading ? <Box sx={{ py: 6, textAlign: "center" }}><CircularProgress aria-label="Đang tải sách gợi ý" /></Box>
        : error ? <Alert severity="error" action={<Button color="inherit" onClick={() => setReload((v) => v + 1)}>Thử lại</Button>}>{error}</Alert>
        : items.length === 0 ? <EmptyState icon={RecommendRoundedIcon} title="Chưa có sách phù hợp để gợi ý"
          description="Bạn có thể khám phá thêm các đầu sách trong danh mục thư viện."
          actionText="Xem tất cả sách" actionTo="/user/books" />
        : <Box sx={{ display: "grid", gridTemplateColumns: { xs: "1fr", sm: "repeat(2, 1fr)", lg: "repeat(3, 1fr)" }, gap: 2.5 }}>
          {items.map(({ book, reason }) => <Paper key={book.id} variant="outlined"
            sx={{ borderRadius: 2.5, overflow: "hidden", display: "flex", flexDirection: "column" }}>
            <Cover book={book} />
            <Box sx={{ p: 2, display: "flex", flexDirection: "column", flex: 1, gap: 1 }}>
              <Typography variant="caption" color="primary.main">{book.genreName}</Typography>
              <Typography fontWeight={700}>{book.title}</Typography>
              <Typography variant="body2" color="text.secondary">{book.author || "Chưa cập nhật tác giả"}</Typography>
              <Typography variant="caption" color="text.secondary" sx={{ mb: 1 }}>{reason}</Typography>
              <Button component={Link} to={`/user/books/${book.id}`} variant="outlined" sx={{ mt: "auto" }}>Xem chi tiết</Button>
            </Box>
          </Paper>)}
        </Box>}
    </Box>
  );
};
export default Recommandation;