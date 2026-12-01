import { useState, Suspense } from "react";
import { Box, Toolbar } from "@mui/material";
import { Outlet } from "react-router-dom";
import AdminSidebar, { adminDrawerWidth } from "./AdminSidebar";
import AdminTopbar from "./AdminTopbar";
import PageLoader from "../../../components/PageLoader";

const AdminLayout = () => {
  const [mobileOpen, setMobileOpen] = useState(false);
  return (
    <Box
      sx={{
        display: "flex",
        minHeight: "100vh",
        bgcolor: "background.default",
      }}
    >
      <AdminTopbar
        onMenuClick={() => setMobileOpen((open) => !open)}
      />
      <AdminSidebar
        mobileOpen={mobileOpen}
        onClose={() => setMobileOpen(false)}
      />
      <Box
        component="main"
        sx={{
          flexGrow: 1,
          minWidth: 0,
          width: { md: `calc(100% - ${adminDrawerWidth}px)` },
          minHeight: "100vh",
        }}
      >
        <Toolbar />
        <Box
          sx={{
            px: { xs: 2, sm: 3, lg: 4 },
          }}
        >
          <Suspense fallback={<PageLoader />}>
            <Outlet />
          </Suspense>
        </Box>
      </Box>
    </Box>
  );
};

export default AdminLayout;
