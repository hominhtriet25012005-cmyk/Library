package com.library.domain;

/** Vai trò tài khoản dùng để phân quyền các chức năng trong Website. */
public enum UserRole {

    /** Bạn đọc đã đăng ký hoặc đăng nhập. */
    ROLE_USER,

    /** Quản trị viên được phép quản lý nghiệp vụ và dữ liệu thư viện. */
    ROLE_ADMIN
}
