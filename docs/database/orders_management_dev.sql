CREATE DATABASE IF NOT EXISTS `orders_management_dev`
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE `orders_management_dev`;

-- Xóa bảng cũ theo thứ tự phụ thuộc khóa ngoại (nếu chạy lại script từ đầu)
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS `don_hang`;
DROP TABLE IF EXISTS `san_pham`;
DROP TABLE IF EXISTS `loai_san_pham`;
SET FOREIGN_KEY_CHECKS = 1;

-- =============================================================================
-- 1. Bảng Loại sản phẩm (Entity: ProductType)
-- =============================================================================
CREATE TABLE `loai_san_pham` (
    `ma_loai_sp`  BIGINT       NOT NULL AUTO_INCREMENT,
    `ten_loai_sp` VARCHAR(100) NOT NULL,
    CONSTRAINT `pk_loai_san_pham` PRIMARY KEY (`ma_loai_sp`),
    CONSTRAINT `uk_loai_san_pham_ten` UNIQUE (`ten_loai_sp`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 2. Bảng Sản phẩm (Entity: Product)
-- =============================================================================
CREATE TABLE `san_pham` (
    `ma_sp`         BIGINT         NOT NULL AUTO_INCREMENT,
    `ten_sp`        VARCHAR(200)   NOT NULL,
    `gia_sp`        DECIMAL(15, 2) NOT NULL,
    `tinh_trang_sp` VARCHAR(100)   NULL,
    `ma_loai_sp`    BIGINT         NOT NULL,
    CONSTRAINT `pk_san_pham` PRIMARY KEY (`ma_sp`),
    CONSTRAINT `chk_san_pham_gia` CHECK (`gia_sp` >= 0),
    CONSTRAINT `fk_san_pham_loai_sp` FOREIGN KEY (`ma_loai_sp`)
        REFERENCES `loai_san_pham` (`ma_loai_sp`)
        ON UPDATE RESTRICT
        ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX `idx_san_pham_ma_loai_sp` ON `san_pham` (`ma_loai_sp`);

-- =============================================================================
-- 3. Bảng Đơn hàng (Entity: Order)
-- =============================================================================
CREATE TABLE `don_hang` (
    `ma_don_hang` BIGINT   NOT NULL AUTO_INCREMENT,
    `ngay_mua`    DATETIME NOT NULL,
    `so_luong`    INT      NOT NULL,
    `ma_sp`       BIGINT   NOT NULL,
    CONSTRAINT `pk_don_hang` PRIMARY KEY (`ma_don_hang`),
    CONSTRAINT `chk_don_hang_so_luong` CHECK (`so_luong` > 0),
    CONSTRAINT `fk_don_hang_san_pham` FOREIGN KEY (`ma_sp`)
        REFERENCES `san_pham` (`ma_sp`)
        ON UPDATE RESTRICT
        ON DELETE RESTRICT
) ENGINE=InnoDB AUTO_INCREMENT=200 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX `idx_don_hang_ngay_mua` ON `don_hang` (`ngay_mua`);
CREATE INDEX `idx_don_hang_ma_sp` ON `don_hang` (`ma_sp`);

-- =============================================================================
-- 4. Dữ liệu mẫu (Seed Data) - Đủ dữ liệu để kiểm thử YC1..YC5 (3 trang x 5 đơn)
-- =============================================================================

-- 4.1. Loại sản phẩm
INSERT INTO `loai_san_pham` (`ma_loai_sp`, `ten_loai_sp`) VALUES
    (1, 'Điện thoại'),
    (2, 'Laptop'),
    (3, 'Máy tính bảng'),
    (4, 'Phụ kiện');

-- 4.2. Sản phẩm
INSERT INTO `san_pham` (`ma_sp`, `ten_sp`, `gia_sp`, `tinh_trang_sp`, `ma_loai_sp`) VALUES
    (1,  'iPhone X',              1000.00, 'Đang bán', 1),
    (2,  'Samsung Note 10',       1200.00, 'Đang bán', 1),
    (3,  'iPhone 8 Plus 128GB',    500.00, 'Đang bán', 1),
    (4,  'Oppo F10',               350.00, 'Đang bán', 1),
    (5,  'Dell Vostro 5302',       400.00, 'Đang bán', 2),
    (6,  'Acer 5302',              600.00, 'Đang bán', 2),
    (7,  'MacBook Pro 14 M3',     1800.00, 'Đang bán', 2),
    (8,  'ThinkPad X1 Carbon',    1500.00, 'Đang bán', 2),
    (9,  'iPad Pro 11 inch',       950.00, 'Đang bán', 3),
    (10, 'Samsung Galaxy Tab S9',  850.00, 'Đang bán', 3),
    (11, 'AirPods Pro 2',          250.00, 'Đang bán', 4),
    (12, 'Logitech MX Master 3S',  120.00, 'Đang bán', 4);

-- 4.3. Đơn hàng (Mã bắt đầu từ 200 giống hình minh họa đề thi, gồm 15 đơn = 3 trang, ngày từ tháng 11/2026 đến 11/12/2026)
INSERT INTO `don_hang` (`ma_don_hang`, `ngay_mua`, `so_luong`, `ma_sp`) VALUES
    (200, '2026-11-02 09:30:00', 1, 1),   -- iPhone X             (1000 x 1 = 1000)
    (201, '2026-11-05 14:15:00', 2, 2),   -- Samsung Note 10      (1200 x 2 = 2400)
    (202, '2026-11-08 10:00:00', 3, 5),   -- Dell Vostro 5302     ( 400 x 3 = 1200)
    (203, '2026-11-11 16:45:00', 1, 6),   -- Acer 5302            ( 600 x 1 =  600)
    (204, '2026-11-14 11:20:00', 2, 3),   -- iPhone 8 Plus 128GB  ( 500 x 2 = 1000)
    (205, '2026-11-17 08:10:00', 3, 4),   -- Oppo F10             ( 350 x 3 = 1050)
    (206, '2026-11-20 10:00:00', 2, 7),   -- MacBook Pro 14 M3    (1800 x 2 = 3600)
    (207, '2026-11-23 15:30:00', 1, 8),   -- ThinkPad X1 Carbon   (1500 x 1 = 1500)
    (208, '2026-11-26 19:00:00', 3, 9),   -- iPad Pro 11 inch     ( 950 x 3 = 2850)
    (209, '2026-11-29 11:45:00', 4, 11),  -- AirPods Pro 2        ( 250 x 4 = 1000)
    (210, '2026-12-01 13:00:00', 2, 10),  -- Samsung Galaxy Tab S9( 850 x 2 = 1700)
    (211, '2026-12-03 09:00:00', 5, 12),  -- Logitech MX Master 3S( 120 x 5 =  600)
    (212, '2026-12-06 17:20:00', 3, 7),   -- MacBook Pro 14 M3    (1800 x 3 = 5400)
    (213, '2026-12-09 12:10:00', 2, 8),   -- ThinkPad X1 Carbon   (1500 x 2 = 3000)
    (214, '2026-12-11 09:45:00', 4, 1);   -- iPhone X             (1000 x 4 = 4000)

-- =============================================================================
-- 5. Câu lệnh kiểm tra nhanh sau khi chạy script
-- =============================================================================
SELECT
    dh.ma_don_hang                     AS ma_don_hang,
    sp.ten_sp                          AS ten_san_pham,
    sp.gia_sp                          AS gia_usd,
    lsp.ten_loai_sp                    AS loai_san_pham,
    DATE_FORMAT(dh.ngay_mua, '%d/%m/%Y') AS ngay_mua,
    dh.so_luong                        AS so_luong,
    (sp.gia_sp * dh.so_luong)          AS tong_tien_usd
FROM don_hang dh
JOIN san_pham sp ON dh.ma_sp = sp.ma_sp
JOIN loai_san_pham lsp ON sp.ma_loai_sp = lsp.ma_loai_sp
ORDER BY dh.ma_don_hang ASC;
