USE library_db1;

SET @email_can_tra_cuu = 'nhap-email-can-tra-cuu';
SELECT
    u.id,
    u.full_name,
    u.email,
    u.role,
    u.verified,
    (SELECT COUNT(*) FROM reservations r
     WHERE r.user_id = u.id) AS so_luot_dat_giu,
    (SELECT COUNT(*) FROM book_loans bl
     WHERE bl.user_id = u.id) AS so_luot_muon,
    (SELECT COUNT(*) FROM subscriptions s
     WHERE s.user_id = u.id) AS so_luot_dang_ky_goi,
    (SELECT COUNT(*) FROM payments p
     WHERE p.user_id = u.id) AS so_giao_dich,
    (SELECT COUNT(*) FROM payments p
     WHERE p.user_id = u.id AND p.status = 'SUCCESS') AS so_giao_dich_thanh_cong
FROM library_db1.users u
WHERE u.email = @email_can_tra_cuu;

SELECT id, full_name, email, phone, role, verified, created_at, last_login
FROM library_db1.users
ORDER BY id;

SELECT *
FROM library_db1.payments;

SELECT tc.table_name, tc.constraint_name, cc.check_clause FROM information_schema.table_constraints tc JOIN information_schema.check_constraints cc ON cc.constraint_schema=tc.constraint_schema AND cc.constraint_name=tc.constraint_name WHERE tc.table_schema='library_db1' AND tc.table_name IN ('subscriptions','payments') AND tc.constraint_type='CHECK' ORDER BY tc.table_name, tc.constraint_name;
