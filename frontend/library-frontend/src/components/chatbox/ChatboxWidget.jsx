import { useEffect, useRef, useState } from "react";
import {
  Alert, Avatar, Box, Fab, IconButton, Link as MuiLink, Paper, Portal, Stack, TextField, Tooltip, Typography,
} from "@mui/material";
import ChatRoundedIcon from "@mui/icons-material/ChatRounded";
import CloseRoundedIcon from "@mui/icons-material/CloseRounded";
import SendRoundedIcon from "@mui/icons-material/SendRounded";
import RestartAltRoundedIcon from "@mui/icons-material/RestartAltRounded";
import { Link } from "react-router-dom";
import { chatbotApi } from "../../api/chatbot";

const chatLayer = (theme) => theme.zIndex.appBar + 1;

function isLibraryLink(url) {
  return typeof url === "string" &&
    /^(\/books(?:\/\d+)?|\/about(?:#[a-z-]+)?|\/contact|\/register|\/user\/subscriptions)$/.test(url);
}

export default function ChatboxWidget() {
  const [availability, setAvailability] = useState("loading");
  const enabled = availability === "ready";
  const [open, setOpen] = useState(false);
  const [draft, setDraft] = useState("");
  const [messages, setMessages] = useState([]);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const pending = useRef(null);
  const transcript = useRef(null);
  const launcher = useRef(null);

  useEffect(() => {
    const controller = new AbortController();
    chatbotApi.availability({ signal: controller.signal })
      .then((data) => {
        if (!controller.signal.aborted) setAvailability(data?.enabled === true ? "ready" : "unavailable");
      })
      .catch(() => {
        if (!controller.signal.aborted) setAvailability("unavailable");
      });
    return () => {
      controller.abort();
      pending.current?.abort();
    };
  }, []);

  useEffect(() => {
    if (open && transcript.current) {
      transcript.current.scrollTop = transcript.current.scrollHeight;
    }
  }, [open, messages, busy, error]);

  function cancelRequest() {
    pending.current?.abort();
    pending.current = null;
    setBusy(false);
  }

  async function send(value) {
    const message = value.trim();
    if (!enabled || !message || message.length > 1000 || pending.current) return;
    const controller = new AbortController();
    pending.current = controller;
    setDraft(message);
    setBusy(true);
    setError("");
    const history = messages.slice(-8).map(({ role, content }) => ({
      role,
      content: content.slice(0, 1000),
    }));
    try {
      const result = await chatbotApi.sendMessage({ message, history }, { signal: controller.signal });
      if (controller.signal.aborted) return;
      if (typeof result?.answer !== "string") throw new Error("Phản hồi của Chatbox không hợp lệ.");
      setMessages((previous) => [
        ...previous,
        { role: "user", content: message },
        { role: "assistant", content: result.answer, sources: result.sources },
      ]);
      setDraft("");
    } catch (failure) {
      if (!controller.signal.aborted) setError(failure.message || "Không thể gửi câu hỏi.");
    } finally {
      if (pending.current === controller) {
        pending.current = null;
        setBusy(false);
      }
    }
  }

  function closeChat() {
    setOpen(false);
    launcher.current?.focus();
  }

  const hasConversation = messages.length > 0 || Boolean(draft || error);

  return (
    <Portal>
      <Fab
        ref={launcher}
        color="primary"
        aria-label={open ? "Thu gọn trợ lý thư viện" : "Mở trợ lý thư viện"}
        aria-expanded={open}
        aria-controls={open ? "library-chat-panel" : undefined}
        onClick={() => setOpen((previous) => !previous)}
        sx={{ position: "fixed", right: { xs: 12, sm: 24 }, bottom: { xs: 12, sm: 24 }, zIndex: chatLayer }}
      >
        {open ? <CloseRoundedIcon /> : <ChatRoundedIcon />}
      </Fab>
      {open && (
        <Paper
          id="library-chat-panel"
          component="section"
          role="dialog"
          aria-labelledby="library-chat-title"
          elevation={12}
          onKeyDown={(event) => {
            if (event.key === "Escape") {
              event.stopPropagation();
              closeChat();
            }
          }}
          sx={{
            position: "fixed", right: { xs: 12, sm: 24 }, bottom: { xs: 80, sm: 92 },
            width: "min(400px, calc(100vw - 24px))",
            height: { xs: "min(540px, calc(100dvh - 96px))", sm: "min(560px, calc(100dvh - 116px))" },
            display: "flex", flexDirection: "column", overflow: "hidden", borderRadius: 3,
            border: "1px solid", borderColor: "divider", zIndex: chatLayer,
          }}
        >
          <Stack direction="row" alignItems="center" spacing={1.25} sx={{ p: 1.5, bgcolor: "primary.main", color: "primary.contrastText" }}>
            <Avatar sx={{ width: 36, height: 36, bgcolor: "rgba(255,255,255,0.18)", color: "inherit" }}>
              <ChatRoundedIcon fontSize="small" />
            </Avatar>
            <Typography id="library-chat-title" component="h2" sx={{ flex: 1, color: "#fff", fontWeight: 700 }}>
              Trợ lý thư viện
            </Typography>
            {hasConversation && (
              <Tooltip title="Xóa hội thoại">
                <IconButton color="inherit" aria-label="Xóa hội thoại" onClick={() => {
                  cancelRequest();
                  setMessages([]);
                  setDraft("");
                  setError("");
                }}>
                  <RestartAltRoundedIcon fontSize="small" />
                </IconButton>
              </Tooltip>
            )}
            <IconButton color="inherit" aria-label="Thu gọn khung chat" onClick={closeChat}>
              <CloseRoundedIcon fontSize="small" />
            </IconButton>
          </Stack>

          <Stack ref={transcript} spacing={1.5} role="log" aria-label="Hội thoại"
            sx={{ flex: 1, minHeight: 0, overflowY: "auto", overscrollBehavior: "contain", p: 2, bgcolor: "background.default" }}>
            <MessageBubble content="Xin chào! Bạn muốn tìm sách hay hỏi về quy định của thư viện?" />
            {messages.map(({ content, role, sources }, index) => (
              <MessageBubble key={index} content={content} role={role} sources={sources} onLinkClick={closeChat} />
            ))}
            {busy && (
              <>
                <MessageBubble role="user" content={draft} />
                <Typography role="status" variant="body2" color="text.secondary">Đang trả lời…</Typography>
              </>
            )}
            {availability === "loading" && <Typography role="status" variant="body2">Đang kết nối…</Typography>}
            {availability === "unavailable" && <Alert severity="info">Trợ lý hiện chưa sẵn sàng.</Alert>}
            {error && <Alert severity="error">{error}</Alert>}
          </Stack>

          <Box component="form" onSubmit={(event) => { event.preventDefault(); void send(draft); }}
            sx={{ p: 1.5, borderTop: "1px solid", borderColor: "divider" }}>
            <Stack direction="row" alignItems="flex-end" spacing={1}>
              <TextField fullWidth multiline size="small" maxRows={4} placeholder="Nhập tin nhắn…"
                disabled={!enabled || busy} value={draft}
                slotProps={{ htmlInput: { maxLength: 1000, "aria-label": "Nhập tin nhắn" } }}
                onChange={(event) => setDraft(event.target.value)}
                onKeyDown={(event) => {
                  if (event.key === "Enter" && !event.shiftKey && !event.nativeEvent.isComposing) {
                    event.preventDefault();
                    void send(draft);
                  }
                }}
                sx={{
                  "& .MuiOutlinedInput-root": { borderRadius: 3, color: "#24352d" },
                  "& textarea::placeholder": { color: "#526158", opacity: 1 },
                }}
              />
              <IconButton type="submit" aria-label={error ? "Thử gửi lại" : "Gửi tin nhắn"}
                disabled={!enabled || busy || !draft.trim()}
                sx={{
                  bgcolor: "primary.main", color: "primary.contrastText",
                  "&:hover": { bgcolor: "primary.dark" },
                  "&.Mui-disabled": { bgcolor: "action.disabledBackground", color: "action.disabled" },
                }}>
                <SendRoundedIcon fontSize="small" />
              </IconButton>
            </Stack>
            {enabled && (
              <Typography variant="caption" color="text.secondary" sx={{ display: "block", mt: 0.75 }}>
                Tin nhắn được gửi đến AI. Tránh nhập thông tin cá nhân.
              </Typography>
            )}
          </Box>
        </Paper>
      )}
    </Portal>
  );
}

function MessageBubble({ content, role = "assistant", sources, onLinkClick }) {
  const fromUser = role === "user";
  const links = Array.isArray(sources) ? sources.filter((source) => isLibraryLink(source?.url)) : [];
  return (
    <Box sx={{
      alignSelf: fromUser ? "flex-end" : "flex-start",
      bgcolor: fromUser ? "#2d5548" : "background.paper",
      color: fromUser ? "#fff" : "#24352d",
      border: "1px solid", borderColor: fromUser ? "transparent" : "divider",
      borderRadius: 3, [fromUser ? "borderBottomRightRadius" : "borderBottomLeftRadius"]: 4,
      px: 1.5, py: 1, maxWidth: "88%", overflowWrap: "anywhere",
    }}>
      <Typography variant="body2" sx={{ color: "inherit", whiteSpace: "pre-wrap" }}>{content}</Typography>
      {links.length > 0 && (
        <Stack spacing={0.5} sx={{ mt: 1 }}>
          {links.map((source, index) => (
            <MuiLink key={index} component={Link} to={source.url} variant="body2" onClick={onLinkClick}>
              {source.title}
            </MuiLink>
          ))}
        </Stack>
      )}
    </Box>
  );
}
