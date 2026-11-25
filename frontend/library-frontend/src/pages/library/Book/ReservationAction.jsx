import { useEffect, useState } from "react";
import {
  Alert,
  Box,
  Button,
  CircularProgress,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  IconButton,
  TextField,
  Typography,
} from "@mui/material";
import CloseRoundedIcon from "@mui/icons-material/CloseRounded";
import EventAvailableRoundedIcon from "@mui/icons-material/EventAvailableRounded";
import { Link } from "react-router-dom";
import { loansApi } from "../../../api/loans.js";
import { reservationsApi } from "../../../api/reservations.js";
import { canCreateReservation } from "../MyReservations/reservationRules.js";

const ReservationAction = ({ book, onSuccess }) => {
  const [open, setOpen] = useState(false);
  const [notes, setNotes] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  const [completed, setCompleted] = useState(false);
  const [membershipCheck, setMembershipCheck] = useState(null);
  const canReserveBook = canCreateReservation(book);
  const currentMembershipCheck =
    membershipCheck?.bookId === book?.id ? membershipCheck : null;
  const membershipStatus = currentMembershipCheck?.status ?? "checking";
  const membershipError = currentMembershipCheck?.error ?? "";
  const hasCopies = Number(book?.availableCopies) > 0;

  useEffect(() => {
    if (!canReserveBook) return undefined;

    const controller = new AbortController();

    loansApi
      .activeSubscription({ signal: controller.signal })
      .then(() =>
        setMembershipCheck({ bookId: book.id, status: "active", error: "" }),
      )
      .catch((failure) => {
        if (controller.signal.aborted) return;
        if (failure.status === 404) {
          setMembershipCheck({ bookId: book.id, status: "missing", error: "" });
          return;
        }
        setMembershipCheck({
          bookId: book.id,
          status: "error",
          error: failure.message,
        });
      });

    return () => controller.abort();
  }, [canReserveBook, book?.id]);

  if (!canReserveBook) return null;

  if (membershipStatus === "checking" || membershipStatus === "idle") {
    return (
      <Box sx={{ display: "flex", alignItems: "center", gap: 1.25, py: 1 }}>
        <CircularProgress size={18} />
        <Typography variant="body2" color="text.secondary">
          Đang kiểm tra gói thành viên để đặt giữ sách…
        </Typography>
      </Box>
    );
  }

  if (membershipStatus === "missing") {
    return (
      <Alert severity="info" sx={{ borderRadius: 2 }}>
        <Box>
          Bạn cần có gói thành viên đang hoạt động để đăng ký mượn sách.
          <Button
            component={Link}
            to="/user/subscriptions"
            size="small"
            sx={{
              display: "block",
              mt: 0.5,
              fontWeight: 750,
              textTransform: "none",
            }}
          >
            Xem và đăng ký gói thành viên
          </Button>
        </Box>
      </Alert>
    );
  }

  if (membershipStatus === "error") {
    return (
      <Alert severity="error" sx={{ borderRadius: 2 }}>
        Không kiểm tra được gói thành viên: {membershipError}
      </Alert>
    );
  }

  const create = async () => {
    setBusy(true);
    setError("");
    try {
      const reservation = await reservationsApi.create(book.id, notes.trim());
      setCompleted(reservation);
      setOpen(false);
      onSuccess?.();
    } catch (failure) {
      if (
        failure.status === 400 &&
        failure.message?.includes("gói thành viên đang hoạt động")
      ) {
        setMembershipCheck({ bookId: book.id, status: "missing", error: "" });
        setOpen(false);
        return;
      }
      setError(failure.message);
    } finally {
      setBusy(false);
    }
  };

  return (
    <Box>
      {completed ? (
        <Alert severity="success" sx={{ borderRadius: 2 }}>
          {completed?.status === "AVAILABLE"
            ? "Đã đăng ký mượn. Sách đang chờ Quản trị viên xác nhận giao. "
            : `Đã vào hàng chờ${completed?.queuePosition ? ` vị trí #${completed.queuePosition}` : ""}. `}
          <Button
            component={Link}
            to="/user/my-reservations"
            size="small"
            sx={{ fontWeight: 750, textTransform: "none", ml: 1 }}
          >
            {completed?.status === "AVAILABLE"
              ? "Xem yêu cầu mượn →"
              : "Xem vị trí hàng đợi →"}
          </Button>
        </Alert>
      ) : (
        <Button
          variant="contained"
          color="primary"
          startIcon={<EventAvailableRoundedIcon />}
          onClick={() => {
            setError("");
            setOpen(true);
          }}
          sx={{
            borderRadius: "10px",
            textTransform: "none",
            fontWeight: 700,
            px: 2.5,
            py: 1,
            boxShadow: "0 2px 8px rgba(23,105,255,0.25)",
          }}
        >
          {hasCopies ? "Đăng ký mượn sách" : "Đặt giữ sách (Xếp hàng)"}
        </Button>
      )}

      {/* Dialog đặt giữ */}
      <Dialog
        open={open}
        onClose={busy ? undefined : () => setOpen(false)}
        fullWidth
        maxWidth="xs"
        slotProps={{ paper: { sx: { borderRadius: 3, p: 1 } } }}
      >
        <DialogTitle
          sx={{
            display: "flex",
            justifyContent: "space-between",
            alignItems: "center",
            pb: 1,
          }}
        >
          <Typography variant="h6" sx={{ fontWeight: 750, color: "#1b2e27" }}>
            {hasCopies ? "Đăng ký mượn sách" : "Đặt giữ cuốn sách này"}
          </Typography>
          <IconButton
            size="small"
            onClick={() => setOpen(false)}
            disabled={busy}
          >
            <CloseRoundedIcon fontSize="small" />
          </IconButton>
        </DialogTitle>
        <DialogContent dividers sx={{ py: 2 }}>
          <Box sx={{ display: "grid", gap: 2 }}>
            <Box
              sx={{
                p: 1.5,
                bgcolor: "#f8fafc",
                borderRadius: 2,
                border: "1px solid #e2e8f0",
              }}
            >
              <Typography
                variant="subtitle2"
                sx={{ fontWeight: 750, color: "#1e293b" }}
              >
                {book.title}
              </Typography>
              <Typography variant="caption" sx={{ color: "#64748b" }}>
                Tác giả: {book.author}
              </Typography>
            </Box>

            <Alert
              severity="info"
              sx={{ borderRadius: 2, fontSize: "0.8125rem" }}
            >
              {hasCopies
                ? "Yêu cầu của bạn sẽ chờ Quản trị viên xác nhận giao sách. Ngày mượn và hạn trả chỉ bắt đầu khi Quản trị viên giao sách."
                : "Sách hiện đã hết bản sẵn có. Khi xác nhận, hệ thống sẽ xếp bạn vào hàng chờ và báo khi đến lượt nhận."}
            </Alert>

            <Alert severity="warning" sx={{ borderRadius: 2 }}>
              <Typography variant="subtitle2" sx={{ fontWeight: 700, mb: 0.5 }}>
                Lưu ý khi mượn sách
              </Typography>
              <Typography variant="body2" sx={{ mb: 0.5 }}>
                <strong>Trả quá hạn:</strong> 5.000 đ/ngày/cuốn, tối đa bằng giá
                tham chiếu của sách.
              </Typography>
              <Typography variant="body2">
                <strong>Hư hỏng hoặc mất sách:</strong> bồi thường theo mức độ
                và quy định thư viện.
              </Typography>
              <Button
                component={Link}
                to="/about#muc-phat-boi-thuong"
                target="_blank"
                rel="noopener noreferrer"
                size="small"
                sx={{
                  mt: 1,
                  p: 0,
                  textAlign: "left",
                  textTransform: "none",
                  textDecoration: "underline",
                }}
              >
                Xem chi tiết mức phạt và bồi thường
              </Button>
            </Alert>

            <TextField
              fullWidth
              size="small"
              multiline
              minRows={2}
              label="Ghi chú (Không bắt buộc)"
              value={notes}
              onChange={(event) => setNotes(event.target.value)}
              sx={{ "& .MuiOutlinedInput-root": { borderRadius: "10px" } }}
            />

            {error && (
              <Alert severity="error" sx={{ borderRadius: 2 }}>
                {error}
              </Alert>
            )}
          </Box>
        </DialogContent>
        <DialogActions sx={{ px: 3, py: 2 }}>
          <Button
            disabled={busy}
            onClick={() => setOpen(false)}
            sx={{ textTransform: "none", fontWeight: 600, color: "#64748b" }}
          >
            Hủy
          </Button>
          <Button
            disabled={busy}
            variant="contained"
            onClick={create}
            sx={{
              borderRadius: "10px",
              textTransform: "none",
              fontWeight: 700,
              px: 2.5,
            }}
          >
            {busy
              ? "Đang xử lý…"
              : hasCopies
                ? "Gửi yêu cầu mượn"
                : "Xác nhận đặt giữ"}
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
};

export default ReservationAction;
