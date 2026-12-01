import { Box, Paper, Typography } from "@mui/material";
import { Link as RouterLink } from "react-router-dom";
import AutoStoriesRoundedIcon from "@mui/icons-material/AutoStoriesRounded";

const AuthShell = ({ title, subtitle, children, maxWidth = 480 }) => (
  <Box
    component="main"
    sx={{
      minHeight: "100vh",
      bgcolor: () => "#FAF8F3",
      background: () =>
        "radial-gradient(circle at 50% 15%, #ffffff 0%, #FAF8F3 60%, #F3EFE6 100%)",
      display: "flex",
      flexDirection: "column",
      alignItems: "center",
      justifyContent: "center",
      px: { xs: 2, sm: 3 },
      py: { xs: 4, sm: 6 },
    }}
  >
    <Paper
      elevation={0}
      component="section"
      sx={{
        width: "100%",
        maxWidth: { xs: "100%", sm: maxWidth },
        borderRadius: 4,
        bgcolor: "background.paper",
        border: 1,
        borderColor: "divider",
        boxShadow:
          "0 20px 40px -15px rgba(15, 23, 42, 0.08), 0 4px 12px -2px rgba(15, 23, 42, 0.03)",
        p: { xs: 3, sm: 4.5 },
      }}
    >
      {/* Khối nhận diện thương hiệu xếp dọc cân đối riêng cho trang Xác thực */}
      <Box
        sx={{
          display: "flex",
          flexDirection: "column",
          alignItems: "center",
          textAlign: "center",
          pt: { xs: 0.5, sm: 1 },
          mb: 3,
        }}
      >
        <Box
          component={RouterLink}
          to="/"
          aria-label="Về trang chủ Thư viện Kinh sách Phật giáo"
          sx={{
            display: "inline-flex",
            flexDirection: "column",
            alignItems: "center",
            textDecoration: "none",
            transition: "transform 0.2s ease",
            "&:hover": {
              transform: "translateY(-1px)",
            },
          }}
        >
          <Box
            sx={{
              width: 52,
              height: 52,
              borderRadius: "50%",
              bgcolor: "#315B4C",
              color: "#ffffff",
              border: "2px solid rgba(169, 130, 71, 0.75)",
              display: "flex",
              alignItems: "center",
              justifyContent: "center",
              boxShadow: "0 8px 20px rgba(49, 91, 76, 0.24)",
            }}
          >
            <AutoStoriesRoundedIcon sx={{ fontSize: 26 }} />
          </Box>
          <Typography
            component="span"
            sx={{
              mt: 1.5,
              fontSize: { xs: "0.95rem", sm: "1.05rem" },
              fontWeight: 750,
              letterSpacing: "0.06em",
              textTransform: "uppercase",
              color: "#8C6230",
            }}
          >
            Thư viện Kinh sách Phật giáo
          </Typography>
        </Box>

        <Box
          sx={{
            width: 40,
            height: 2,
            borderRadius: 1,
            bgcolor: "rgba(169, 130, 71, 0.45)",
            my: 1.5,
          }}
        />

        {title && (
          <Typography
            variant="h5"
            sx={{
              fontWeight: 800,
              color: "#1e3a30",
              letterSpacing: "-0.02em",
              fontSize: { xs: "1.4rem", sm: "1.6rem" },
              lineHeight: 1.25,
            }}
          >
            {title}
          </Typography>
        )}
        {subtitle && (
          <Typography
            variant="body2"
            sx={{
              color: "text.secondary",
              maxWidth: 400,
              lineHeight: 1.5,
              fontSize: "0.875rem",
              mt: 0.5,
            }}
          >
            {subtitle}
          </Typography>
        )}
      </Box>

      {/* Nội dung Form */}
      {children}
    </Paper>
  </Box>
);

export default AuthShell;
