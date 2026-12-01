import {
  Button,
  IconButton,
  InputAdornment,
  Paper,
  Stack,
  TextField,
  Tooltip,
} from "@mui/material";
import SearchRoundedIcon from "@mui/icons-material/SearchRounded";
import ClearRoundedIcon from "@mui/icons-material/ClearRounded";
import RestartAltRoundedIcon from "@mui/icons-material/RestartAltRounded";

/**
 * SearchFilterBar - Thanh tìm kiếm và bộ lọc chuẩn hóa
 *
 * @param {string} [searchValue] - Giá trị ô tìm kiếm
 * @param {function} [onSearchChange] - Hàm cập nhật từ khóa tìm kiếm: (val) => void
 * @param {function} [onSearchSubmit] - Hàm submit tìm kiếm (khi nhấn Enter hoặc icon search)
 * @param {string} [searchPlaceholder="Tìm kiếm..."] - Gợi ý trong ô tìm kiếm
 * @param {React.ReactNode} [children] - Các bộ lọc bổ sung (Select, DatePicker...)
 * @param {React.ReactNode} [filters] - Các bộ lọc bổ sung truyền qua prop
 * @param {function} [onReset] - Hàm đặt lại toàn bộ bộ lọc
 * @param {React.ReactNode} [actions] - Các nút thao tác bổ sung bên phải
 */
export const SearchFilterBar = ({
  searchValue,
  onSearchChange,
  onSearchSubmit,
  searchPlaceholder = "Tìm kiếm...",
  searchLabel,
  submitLabel = "Tìm",
  showSearchButton = true,
  children,
  filters,
  onReset,
  actions,
  searchSx = {},
  sx = {},
}) => {
  const handleKeyDown = (event) => {
    if (event.key === "Enter" && onSearchSubmit) {
      event.preventDefault();
      onSearchSubmit(searchValue);
    }
  };

  const hasSearch = onSearchChange !== undefined;

  return (
    <Paper
      variant="outlined"
      sx={{
        p: { xs: 1.5, sm: 2 },
        mb: 2.5,
        borderRadius: 3,
        bgcolor: "background.paper",
        borderColor: "divider",
        boxShadow: "0 1px 3px rgba(15, 23, 42, 0.03)",
        ...sx,
      }}
    >
      <Stack
        direction="row"
        spacing={1.5}
        useFlexGap
        flexWrap="wrap"
        alignItems="center"
        sx={{ minWidth: 0 }}
      >
        {hasSearch && (
          <TextField
            size="small"
            placeholder={searchPlaceholder}
            value={searchValue ?? ""}
            onChange={(e) => onSearchChange(e.target.value)}
            onKeyDown={handleKeyDown}
            slotProps={{
              htmlInput: { "aria-label": searchLabel || searchPlaceholder },
              input: {
                startAdornment: (
                  <InputAdornment
                    position="start"
                    sx={{
                      color: "text.secondary",
                      cursor: onSearchSubmit ? "pointer" : "default",
                      "&:hover": onSearchSubmit ? { color: "primary.main" } : {},
                    }}
                    onClick={() => onSearchSubmit && onSearchSubmit(searchValue)}
                  >
                    <SearchRoundedIcon fontSize="small" />
                  </InputAdornment>
                ),
                endAdornment: searchValue ? (
                  <InputAdornment position="end">
                    <IconButton
                      size="small"
                      aria-label="Xóa từ khóa tìm kiếm"
                      onClick={() => onSearchChange("")}
                      edge="end"
                    >
                      <ClearRoundedIcon
                        fontSize="small"
                        sx={{ fontSize: 16 }}
                      />
                    </IconButton>
                  </InputAdornment>
                ) : null,
              },
            }}
            sx={{
              flex: { xs: "1 1 100%", sm: "1 1 260px" },
              minWidth: 0,
              width: { xs: "100%", sm: "auto" },
              "& .MuiOutlinedInput-root": {
                height: 40,
                borderRadius: 2,
              },
              ...searchSx,
            }}
          />
        )}

        {(children || filters) && (
          <Stack
            direction={{ xs: "column", sm: "row" }}
            spacing={1.5}
            alignItems={{ xs: "stretch", sm: "center" }}
            useFlexGap
            flexWrap="wrap"
            sx={{
              flex: hasSearch
                ? { xs: "1 1 100%", sm: "0 1 auto" }
                : { xs: "1 1 100%", sm: "1 1 320px" },
              minWidth: 0,
              width: { xs: "100%", sm: "auto" },
              "& > *": {
                width: { xs: "100%", sm: "auto" },
                maxWidth: "100%",
                ...(hasSearch ? {} : { flex: { xs: "1 1 100%", sm: "1 1 160px" } }),
              },
            }}
          >
            {children}
            {filters}
          </Stack>
        )}

        {((onSearchSubmit && showSearchButton) || onReset || actions) && (
          <Stack
            direction="row"
            spacing={1}
            useFlexGap
            flexWrap="wrap"
            alignItems="center"
            justifyContent="flex-end"
            sx={{
              flex: { xs: "1 1 100%", sm: "0 0 auto" },
              minWidth: 0,
              width: { xs: "100%", sm: "auto" },
            }}
          >
            {onSearchSubmit && showSearchButton && (
              <Button
                variant="outlined"
                size="small"
                onClick={() => onSearchSubmit(searchValue)}
              >
                {submitLabel}
              </Button>
            )}
            {onReset && (
              <Tooltip title="Đặt lại bộ lọc">
                <IconButton
                  size="small"
                  onClick={onReset}
                  sx={{
                    height: 38,
                    width: 38,
                    borderRadius: 2,
                    border: "1px solid",
                    borderColor: "divider",
                    color: "text.secondary",
                    "&:hover": {
                      bgcolor: "action.hover",
                      color: "text.primary",
                    },
                  }}
                >
                  <RestartAltRoundedIcon fontSize="small" />
                </IconButton>
              </Tooltip>
            )}
            {actions}
          </Stack>
        )}
      </Stack>
    </Paper>
  );
};

export default SearchFilterBar;
