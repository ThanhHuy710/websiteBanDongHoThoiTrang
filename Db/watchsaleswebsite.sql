/*
 Navicat Premium Data Transfer

 Source Server         : localhost_3306
 Source Server Type    : MySQL
 Source Server Version : 80044
 Source Host           : localhost:3306
 Source Schema         : watchsaleswebsite

 Target Server Type    : MySQL
 Target Server Version : 80044
 File Encoding         : 65001

 Date: 11/08/2026 02:08:19
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for blogs
-- ----------------------------
DROP TABLE IF EXISTS `blogs`;
CREATE TABLE `blogs`  (
  `id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `slug` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL,
  `thumbnail` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `user_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT NULL,
  `updated_at` timestamp NULL DEFAULT NULL,
  `deleted_at` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `slug`(`slug` ASC) USING BTREE,
  INDEX `user_id`(`user_id` ASC) USING BTREE,
  CONSTRAINT `blogs_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for branches
-- ----------------------------
DROP TABLE IF EXISTS `branches`;
CREATE TABLE `branches`  (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Mã định danh chi nhánh cửa hàng (UUID)',
  `name` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Tên đầy đủ của chi nhánh (Ví dụ: Duy Anh Watch - 200A Phố Huế)',
  `phone_number` varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'Số điện thoại đường dây nóng của cửa hàng chi nhánh',
  `warehouse_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Khóa ngoại quan hệ 1-1: Mỗi chi nhánh sở hữu duy nhất 1 kho hàng tại chỗ',
  `detailed_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'Địa chỉ số nhà, tên đường chi tiết',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT 'Thời điểm xóa mềm (Soft delete)',
  `lat` double NULL DEFAULT NULL COMMENT 'Vĩ độ (Latitude) của chi nhánh',
  `lng` double NULL DEFAULT NULL COMMENT 'Kinh độ (Longitude) của chi nhánh',
  `from_district_id` int NULL DEFAULT NULL,
  `from_ward_code` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `warehouse_id`(`warehouse_id` ASC) USING BTREE,
  CONSTRAINT `fk_branches_warehouse` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouses` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'Thông tin các Chi nhánh / Showroom trưng bày bán lẻ' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for brands
-- ----------------------------
DROP TABLE IF EXISTS `brands`;
CREATE TABLE `brands`  (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Mã định danh thương hiệu (UUID)',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Tên thương hiệu đồng hồ (Ví dụ: Tissot, Seiko, Casio)',
  `slug` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Đường dẫn thân thiện phục vụ chuẩn SEO web',
  `origin_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Khóa ngoại liên kết tới bảng xuất xứ quốc gia (origins)',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT 'Thời điểm xóa mềm (Soft delete)',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `slug`(`slug` ASC) USING BTREE,
  INDEX `origin_id`(`origin_id` ASC) USING BTREE,
  CONSTRAINT `fk_brands_origin` FOREIGN KEY (`origin_id`) REFERENCES `origins` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'Danh mục Thương hiệu đồng hồ' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for cart_details
-- ----------------------------
DROP TABLE IF EXISTS `cart_details`;
CREATE TABLE `cart_details`  (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Mã định danh dòng sản phẩm trong giỏ (UUID)',
  `cart_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Khóa ngoại liên kết tới giỏ hàng gốc của khách (carts)',
  `variant_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Khóa ngoại xác định mã SKU phiên bản đồng hồ đang thêm vào giỏ (product_variants)',
  `quantity` int NOT NULL DEFAULT 1 COMMENT 'Số lượng tạm thời khách nhấn tăng/giảm trên giao diện Website',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT 'Thời điểm xóa mềm (Soft delete)',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `cart_id`(`cart_id` ASC) USING BTREE,
  INDEX `variant_id`(`variant_id` ASC) USING BTREE,
  CONSTRAINT `fk_cartdetails_cart` FOREIGN KEY (`cart_id`) REFERENCES `carts` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_cartdetails_variant` FOREIGN KEY (`variant_id`) REFERENCES `product_variants` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'Chi tiết các mặt hàng tạm nằm trong giỏ hàng' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for carts
-- ----------------------------
DROP TABLE IF EXISTS `carts`;
CREATE TABLE `carts`  (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Mã định danh giỏ hàng (UUID)',
  `user_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Khóa ngoại quan hệ 1-1 định danh duy nhất: Mỗi người dùng trực tuyến sở hữu một giỏ hàng tạm thời',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT 'Thời điểm xóa mềm (Soft delete)',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `user_id`(`user_id` ASC) USING BTREE,
  CONSTRAINT `fk_carts_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'Giỏ hàng trực tuyến tạm thời của người dùng' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for categories
-- ----------------------------
DROP TABLE IF EXISTS `categories`;
CREATE TABLE `categories`  (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Mã định danh danh mục (UUID)',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Tên danh mục',
  `parent_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'Khóa ngoại trỏ đến danh mục cha',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT 'Thời điểm xóa mềm (Soft delete)',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `fk_categories_parent`(`parent_id` ASC) USING BTREE,
  CONSTRAINT `fk_categories_parent` FOREIGN KEY (`parent_id`) REFERENCES `categories` (`id`) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'Danh mục sản phẩm' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for customer_ranks
-- ----------------------------
DROP TABLE IF EXISTS `customer_ranks`;
CREATE TABLE `customer_ranks`  (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Mã định danh hạng (UUID)',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Tên hạng (Đồng, Bạc, Vàng, Kim Cương)',
  `min_spend` decimal(15, 2) NOT NULL DEFAULT 0.00 COMMENT 'Chi tiêu tối thiểu (0đ, 5tr, 15tr, 30tr)',
  `discount_percent` decimal(5, 2) NOT NULL DEFAULT 0.00 COMMENT 'Phần trăm giảm giá (0, 3, 5, 10)',
  `is_free_shipping` tinyint(1) NOT NULL DEFAULT 0 COMMENT 'Miễn phí vận chuyển (1: Có, 0: Không)',
  `deleted_at` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'Danh mục hạng thẻ VIP' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for dial_shapes
-- ----------------------------
DROP TABLE IF EXISTS `dial_shapes`;
CREATE TABLE `dial_shapes`  (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Mã định danh kiểu dáng mặt (UUID)',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Tên kiểu dáng mặt (Ví dụ: Mặt tròn, Mặt vuông, Mặt Oval)',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT 'Thời điểm xóa mềm (Soft delete)',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'Danh mục Kiểu dáng mặt đồng hồ' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for discount_codes
-- ----------------------------
DROP TABLE IF EXISTS `discount_codes`;
CREATE TABLE `discount_codes`  (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Mã định danh chương trình khuyến mãi (UUID)',
  `type_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Chuỗi mã giảm giá khách nhập lúc thanh toán (Ví dụ: DONGHO2026)',
  `discount_value` decimal(15, 2) NOT NULL COMMENT 'Số tiền hoặc giá trị định lượng được chiết khấu giảm đi',
  `min_order_value` decimal(15, 2) NULL DEFAULT 0.00 COMMENT 'Giá trị đơn tối thiểu',
  `max_discount_amount` decimal(15, 2) NULL DEFAULT NULL COMMENT 'Tiền giảm tối đa (Cho %)',
  `start_date` date NOT NULL COMMENT 'Ngày mã bắt đầu có hiệu lực áp dụng',
  `end_date` date NOT NULL COMMENT 'Ngày mã hết hiệu lực sử dụng',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT 'Thời điểm xóa mềm (Soft delete)',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT 'Mô tả điều kiện áp dụng mã giảm giá',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `code`(`code` ASC) USING BTREE,
  INDEX `fk_discount_codes_types`(`type_id` ASC) USING BTREE,
  CONSTRAINT `fk_discount_codes_types` FOREIGN KEY (`type_id`) REFERENCES `discount_types` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'Quản lý Mã giảm giá khuyến mãi (Voucher)' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for discount_types
-- ----------------------------
DROP TABLE IF EXISTS `discount_types`;
CREATE TABLE `discount_types`  (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Mã định danh (FIXED_AMOUNT, PERCENTAGE,...)',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Tên hiển thị trực quan',
  `deleted_at` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_discount_type_code`(`code` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'Danh mục 4 loại voucher' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for electronic_warranties
-- ----------------------------
DROP TABLE IF EXISTS `electronic_warranties`;
CREATE TABLE `electronic_warranties`  (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Mã định danh thẻ bảo hành điện tử (UUID)',
  `buyer_user_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Khóa ngoại xác định chủ sở hữu hợp pháp của chiếc đồng hồ (users)',
  `serial_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Khóa ngoại quan hệ 1-1 tuyệt đối: Mỗi chiếc đồng hồ vật lý chỉ kích hoạt duy nhất 1 số bảo hành điện tử (inventory_serials)',
  `activation_date` date NOT NULL COMMENT 'Ngày thẻ bắt đầu kích hoạt tính hạn (Tính từ lúc hệ thống đổi trạng thái xuất kho thành công)',
  `expiration_date` date NOT NULL COMMENT 'Ngày hết hạn bảo hành hệ thống (Tự động cộng dồn theo số năm chính sách của hãng)',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT 'Thời điểm xóa mềm (Soft delete)',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `serial_id`(`serial_id` ASC) USING BTREE,
  INDEX `buyer_user_id`(`buyer_user_id` ASC) USING BTREE,
  CONSTRAINT `fk_warranties_serial` FOREIGN KEY (`serial_id`) REFERENCES `inventory_serials` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_warranties_user` FOREIGN KEY (`buyer_user_id`) REFERENCES `users` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'Sổ/Thẻ quản lý Bảo hành điện tử của khách hàng' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for glass_materials
-- ----------------------------
DROP TABLE IF EXISTS `glass_materials`;
CREATE TABLE `glass_materials`  (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Mã định danh chất liệu kính (UUID)',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Tên chất liệu mặt kính (Ví dụ: Kính Sapphire chống trầy, Kính cứng)',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT 'Thời điểm xóa mềm (Soft delete)',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'Danh mục Chất liệu mặt kính đồng hồ' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for import_ticket_details
-- ----------------------------
DROP TABLE IF EXISTS `import_ticket_details`;
CREATE TABLE `import_ticket_details`  (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Mã định danh chi tiết (UUID)',
  `ticket_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Khóa ngoại trỏ đến import_tickets',
  `variant_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Khóa ngoại trỏ đến product_variants (Hàng nhập là hàng nào)',
  `quantity` int NOT NULL COMMENT 'Số lượng nhập của biến thể này',
  `unit_price` decimal(15, 2) NOT NULL COMMENT 'Giá nhập (Giá vốn) tính trên 1 đơn vị',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT 'Thời điểm xóa mềm',
  INDEX `fk_detail_ticket`(`ticket_id` ASC) USING BTREE,
  INDEX `fk_detail_variant`(`variant_id` ASC) USING BTREE,
  CONSTRAINT `fk_detail_ticket` FOREIGN KEY (`ticket_id`) REFERENCES `import_tickets` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_detail_variant` FOREIGN KEY (`variant_id`) REFERENCES `product_variants` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'Chi tiết các mặt hàng trong phiếu nhập' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for import_tickets
-- ----------------------------
DROP TABLE IF EXISTS `import_tickets`;
CREATE TABLE `import_tickets`  (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Mã định danh phiếu nhập hàng (UUID)',
  `supplier_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Khóa ngoại liên kết tới nhà cung cấp giao hàng (suppliers)',
  `receiving_warehouse_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Khóa ngoại xác định hàng sẽ đổ vào kho vật lý nào (warehouses)',
  `admin_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Khóa ngoại xác định tài khoản ADMIN đứng ra lập phiếu nhập kho (users)',
  `total_amount` decimal(15, 2) NOT NULL DEFAULT 0.00 COMMENT 'Tổng giá trị hóa đơn tiền mặt phải thanh toán cho nhà cung cấp',
  `import_date` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Thời điểm thủ kho làm thủ tục nhập hàng hóa vào phần mềm',
  `note` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT 'Ghi chú đi kèm lô hàng nhập',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT 'Thời điểm xóa mềm (Soft delete)',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `supplier_id`(`supplier_id` ASC) USING BTREE,
  INDEX `receiving_warehouse_id`(`receiving_warehouse_id` ASC) USING BTREE,
  INDEX `admin_id`(`admin_id` ASC) USING BTREE,
  CONSTRAINT `fk_imports_admin` FOREIGN KEY (`admin_id`) REFERENCES `users` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_imports_supplier` FOREIGN KEY (`supplier_id`) REFERENCES `suppliers` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_imports_warehouse` FOREIGN KEY (`receiving_warehouse_id`) REFERENCES `warehouses` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'Phiếu nhập hàng hóa từ nhà cung cấp vào kho' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for inventory_serials
-- ----------------------------
DROP TABLE IF EXISTS `inventory_serials`;
CREATE TABLE `inventory_serials`  (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Mã định danh chiếc đồng hồ vật lý đơn lẻ (UUID)',
  `variant_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Khóa ngoại chỉ định chiếc này thuộc SKU phiên bản nào (product_variants)',
  `warehouse_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Khóa ngoại chỉ định chiếc này hiện đang nằm thực tế tại kho của chi nhánh nào (warehouses)',
  `import_ticket_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'Khóa ngoại cho biết chiếc máy này được đưa về từ lô nhập hàng nào (import_tickets)',
  `serial_number` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Số Serial Number riêng biệt dập dưới đáy máy hoặc thẻ tag đi kèm của hãng',
  `life_cycle_status` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Vòng đời sản phẩm: IN_STOCK, SOLD, IN_TRANSIT, IN_WARRANTY',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT 'Thời điểm xóa mềm (Soft delete)',
  `version` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `serial_number`(`serial_number` ASC) USING BTREE,
  INDEX `variant_id`(`variant_id` ASC) USING BTREE,
  INDEX `warehouse_id`(`warehouse_id` ASC) USING BTREE,
  INDEX `import_ticket_id`(`import_ticket_id` ASC) USING BTREE,
  CONSTRAINT `fk_serials_import` FOREIGN KEY (`import_ticket_id`) REFERENCES `import_tickets` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_serials_variant` FOREIGN KEY (`variant_id`) REFERENCES `product_variants` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_serials_warehouse` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouses` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'Danh sách quản lý sản phẩm chi tiết theo mã định danh duy nhất (Serial Number)' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for movement_types
-- ----------------------------
DROP TABLE IF EXISTS `movement_types`;
CREATE TABLE `movement_types`  (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Mã định danh loại bộ máy (UUID)',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Tên loại máy (Ví dụ: Automatic (Cơ), Quartz (Pin), Eco-Drive)',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT 'Thời điểm xóa mềm (Soft delete)',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'Danh mục Loại máy đồng hồ' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for order_details
-- ----------------------------
DROP TABLE IF EXISTS `order_details`;
CREATE TABLE `order_details`  (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Mã định danh dòng chi tiết đơn hàng (UUID)',
  `order_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Khóa ngoại liên kết đến giỏ đơn hàng tổng (orders)',
  `variant_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Khóa ngoại xác định mã SKU biến thể mặt hàng khách chọn mua (product_variants)',
  `quantity` int NOT NULL COMMENT 'Số lượng khách đặt mua của sản phẩm đó trong đơn',
  `price_at_purchase` decimal(15, 2) NOT NULL COMMENT 'Lưu giá thực tế lúc mua đề phòng bảng biến thể điều chỉnh đổi giá sau này',
  `physical_serial_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'ID của số Serial vật lý thực tế được nhân viên quét đóng gói xuất kho gửi đi (để trống khi mới đặt đơn)',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT 'Thời điểm xóa mềm (Soft delete)',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `order_id`(`order_id` ASC) USING BTREE,
  INDEX `variant_id`(`variant_id` ASC) USING BTREE,
  INDEX `physical_serial_id`(`physical_serial_id` ASC) USING BTREE,
  CONSTRAINT `fk_orderdetails_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_orderdetails_serial` FOREIGN KEY (`physical_serial_id`) REFERENCES `inventory_serials` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_orderdetails_variant` FOREIGN KEY (`variant_id`) REFERENCES `product_variants` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'Chi tiết các mặt hàng nằm trong đơn hàng' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for order_discounts
-- ----------------------------
DROP TABLE IF EXISTS `order_discounts`;
CREATE TABLE `order_discounts`  (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Mã định danh bản ghi áp dụng voucher (UUID)',
  `discount_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Khóa ngoại liên kết tới mã giảm giá được chọn (discount_codes)',
  `order_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Khóa ngoại liên kết tới đơn hàng áp dụng (orders)',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT 'Thời điểm xóa mềm (Soft delete)',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `discount_id`(`discount_id` ASC) USING BTREE,
  INDEX `order_id`(`order_id` ASC) USING BTREE,
  CONSTRAINT `fk_orderdisc_discount` FOREIGN KEY (`discount_id`) REFERENCES `discount_codes` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_orderdisc_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'Bảng trung gian lưu vết các mã voucher đã áp dụng cho đơn hàng' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for orders
-- ----------------------------
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders`  (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Mã định danh đơn hàng (UUID)',
  `user_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Khóa ngoại xác định khách hàng thực hiện mua sắm (users)',
  `total_amount` decimal(15, 2) NOT NULL COMMENT 'Tổng số tiền cuối cùng khách phải thanh toán sau khi trừ mọi chiết khấu',
  `status` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Trạng thái xử lý đơn: PENDING, PROCESSING, SHIPPED, DELIVERED, CANCELLED',
  `shipping_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Địa chỉ giao nhận hàng do khách hàng điền',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Thời gian hệ thống nhận đơn mua trực tuyến',
  `cancel_reason` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT 'Lý do ghi nhận khi đơn bị hủy (Ví dụ: Khách bom hàng, Hết hàng trên hệ thống)',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT 'Thời điểm xóa mềm (Soft delete)',
  `payment_method_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Khóa ngoại trỏ đến payment_methods (Ví dụ: Khách chọn COD lúc đặt)',
  `branch_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'Chi nhánh xử lý đơn hàng',
  `version` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `user_id`(`user_id` ASC) USING BTREE,
  INDEX `fk_order_payment_method`(`payment_method_id` ASC) USING BTREE,
  CONSTRAINT `fk_order_payment_method` FOREIGN KEY (`payment_method_id`) REFERENCES `payment_methods` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_orders_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'Quản lý Đơn hàng mua sắm' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for origins
-- ----------------------------
DROP TABLE IF EXISTS `origins`;
CREATE TABLE `origins`  (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Mã định danh xuất xứ (UUID)',
  `country_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Tên quốc gia sản xuất (Ví dụ: Thụy Sỹ, Nhật Bản, Mỹ)',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT 'Thời điểm xóa mềm (Soft delete)',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'Danh mục Xuất xứ của đồng hồ' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for payment_histories
-- ----------------------------
DROP TABLE IF EXISTS `payment_histories`;
CREATE TABLE `payment_histories`  (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Mã định danh giao dịch thanh toán (UUID)',
  `order_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Khóa ngoại xác định thanh toán cho đơn hàng nào (orders)',
  `payment_method_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Khóa ngoại xác định hình thức thanh toán được chọn (payment_methods)',
  `amount` decimal(15, 2) NOT NULL COMMENT 'Số tiền thực tế thực hiện giao dịch qua cổng thanh toán',
  `transaction_status` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Trạng thái cổng kết nối phản hồi: PENDING, SUCCESS, FAILED',
  `transaction_date` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Thời điểm thực hiện quẹt thẻ/chuyển khoản',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT 'Thời điểm xóa mềm (Soft delete)',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `order_id`(`order_id` ASC) USING BTREE,
  INDEX `payment_method_id`(`payment_method_id` ASC) USING BTREE,
  CONSTRAINT `fk_payment_method` FOREIGN KEY (`payment_method_id`) REFERENCES `payment_methods` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_payment_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'Lịch sử nhật ký giao dịch thanh toán tài chính' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for payment_methods
-- ----------------------------
DROP TABLE IF EXISTS `payment_methods`;
CREATE TABLE `payment_methods`  (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Mã định danh phương thức thanh toán (UUID)',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Tên phương thức thanh toán (Ví dụ: COD (Tiền mặt), VNPAY, MOMO)',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT 'Thời điểm xóa mềm (Soft delete)',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'Danh mục Hình thức thanh toán tích hợp trên web' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for product_variants
-- ----------------------------
DROP TABLE IF EXISTS `product_variants`;
CREATE TABLE `product_variants`  (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Mã định danh phiên bản biến thể (UUID)',
  `product_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Khóa ngoại liên kết tới dòng sản phẩm chính (products)',
  `sku` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Mã SKU đại diện cho phiên bản màu/dây cụ thể (Ví dụ: T006.407.11.033.00)',
  `strap_material_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'Khóa ngoại liên kết tới chất liệu dây cụ thể',
  `color_scheme` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Mô tả phối màu sắc chi tiết (Ví dụ: Mặt số màu xanh dương, vỏ mạ vàng hồng)',
  `listed_price` decimal(15, 2) NOT NULL COMMENT 'Giá bán lẻ niêm yết công khai tại cửa hàng (chưa giảm giá)',
  `image_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'Đường dẫn lưu ảnh đại diện cho phiên bản màu này',
  `low_stock_threshold` int NULL DEFAULT NULL COMMENT 'Ngưỡng số lượng báo động hàng sắp hết trong kho để admin nhập thêm',
  `quantity` int NOT NULL COMMENT 'Tổng số lượng tồn kho khả dụng của riêng biến thể này trên toàn hệ thống',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT 'Thời điểm xóa mềm (Soft delete)',
  `version` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `sku`(`sku` ASC) USING BTREE,
  INDEX `product_id`(`product_id` ASC) USING BTREE,
  INDEX `strap_material_id`(`strap_material_id` ASC) USING BTREE,
  CONSTRAINT `fk_variants_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_variants_strap` FOREIGN KEY (`strap_material_id`) REFERENCES `strap_materials` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'Biến thể phiên bản chi tiết của đồng hồ (Phối màu, Dây đeo khác nhau)' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for products
-- ----------------------------
DROP TABLE IF EXISTS `products`;
CREATE TABLE `products`  (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Mã định danh sản phẩm gốc (UUID)',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Tên dòng sản phẩm chính (Ví dụ: Tissot Le Locle Powermatic 80)',
  `category_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'Khóa ngoại liên kết danh mục (categories)',
  `brand_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Khóa ngoại liên kết tới thương hiệu (brands)',
  `watch_type_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'Khóa ngoại liên kết phân loại nam/nữ',
  `movement_type_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'Khóa ngoại liên kết loại bộ máy',
  `dial_shape_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'Khóa ngoại liên kết kiểu dáng mặt',
  `style_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'Khóa ngoại liên kết phong cách',
  `glass_material_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'Khóa ngoại liên kết chất liệu mặt kính',
  `water_resistance` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'Thông số độ chống nước',
  `dial_size` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'Thông số kích thước đường kính mặt số',
  `detailed_description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT 'Bài viết mô tả chi tiết, thông số kỹ thuật của đồng hồ',
  `warranty_months` int NOT NULL DEFAULT 12 COMMENT 'Thời gian bảo hành chính hãng (Tính theo tháng)',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Thời gian đăng sản phẩm lên hệ thống',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT 'Thời điểm xóa mềm (Soft delete)',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `brand_id`(`brand_id` ASC) USING BTREE,
  INDEX `watch_type_id`(`watch_type_id` ASC) USING BTREE,
  INDEX `movement_type_id`(`movement_type_id` ASC) USING BTREE,
  INDEX `dial_shape_id`(`dial_shape_id` ASC) USING BTREE,
  INDEX `style_id`(`style_id` ASC) USING BTREE,
  INDEX `glass_material_id`(`glass_material_id` ASC) USING BTREE,
  INDEX `fk_products_category`(`category_id` ASC) USING BTREE,
  CONSTRAINT `fk_products_brand` FOREIGN KEY (`brand_id`) REFERENCES `brands` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_products_category` FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_products_dial_shape` FOREIGN KEY (`dial_shape_id`) REFERENCES `dial_shapes` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_products_glass` FOREIGN KEY (`glass_material_id`) REFERENCES `glass_materials` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_products_movement_type` FOREIGN KEY (`movement_type_id`) REFERENCES `movement_types` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_products_style` FOREIGN KEY (`style_id`) REFERENCES `styles` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_products_watch_type` FOREIGN KEY (`watch_type_id`) REFERENCES `watch_types` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'Thông tin gốc của Sản phẩm (Đồng hồ)' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for reviews
-- ----------------------------
DROP TABLE IF EXISTS `reviews`;
CREATE TABLE `reviews`  (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Mã định danh bình luận đánh giá (UUID)',
  `user_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Khóa ngoại xác định tài khoản người gửi đánh giá (users)',
  `variant_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Khóa ngoại bắt buộc: Khách hàng đánh giá chính xác trên phiên bản màu/dây họ đã mua (product_variants)',
  `rating_stars` int NOT NULL COMMENT 'Ràng buộc mức chấm điểm đánh giá từ 1 đến 5 sao',
  `comment_content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT 'Nội dung bình luận chia sẻ dạng chữ văn bản',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Ngày giờ đăng tải bình luận lên website công khai',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT 'Thời điểm xóa mềm (Soft delete)',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `user_id`(`user_id` ASC) USING BTREE,
  INDEX `variant_id`(`variant_id` ASC) USING BTREE,
  CONSTRAINT `fk_reviews_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_reviews_variant` FOREIGN KEY (`variant_id`) REFERENCES `product_variants` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'Bình luận và đánh giá sản phẩm của khách hàng' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for strap_materials
-- ----------------------------
DROP TABLE IF EXISTS `strap_materials`;
CREATE TABLE `strap_materials`  (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Mã định danh chất liệu dây (UUID)',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Tên chất liệu dây đeo (Ví dụ: Dây da cá sấu, Thép không gỉ 316L, Dây vải)',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT 'Thời điểm xóa mềm (Soft delete)',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'Danh mục Chất liệu dây đeo đồng hồ' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for styles
-- ----------------------------
DROP TABLE IF EXISTS `styles`;
CREATE TABLE `styles`  (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Mã định danh phong cách (UUID)',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Tên phong cách thiết kế (Ví dụ: Thể thao, Sang trọng, Cổ điển)',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT 'Thời điểm xóa mềm (Soft delete)',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'Danh mục Phong cách đồng hồ' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for suppliers
-- ----------------------------
DROP TABLE IF EXISTS `suppliers`;
CREATE TABLE `suppliers`  (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Mã định danh nhà cung cấp (UUID)',
  `name` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Tên doanh nghiệp phân phối hàng (Ví dụ: Công ty TOP TEN - Nhà phân phối Tissot VN)',
  `phone_number` varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'Số điện thoại liên hệ đại diện nhà cung cấp',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'Email giao dịch',
  `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'Địa chỉ văn phòng nhà cung cấp',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT 'Thời điểm xóa mềm (Soft delete)',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'Thông tin đối tác Nhà cung cấp đầu vào' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for transfer_serial_details
-- ----------------------------
DROP TABLE IF EXISTS `transfer_serial_details`;
CREATE TABLE `transfer_serial_details`  (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Mã định danh dòng chi tiết chuyển kho (UUID)',
  `transfer_ticket_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Khóa ngoại liên kết tới phiếu luân chuyển chính (transfer_tickets)',
  `serial_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Khóa bảo mật: Chỉ đích danh mã định danh chiếc đồng hồ cụ thể nào đang nằm trên xe tải vận chuyển',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT 'Thời điểm xóa mềm (Soft delete)',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `transfer_ticket_id`(`transfer_ticket_id` ASC) USING BTREE,
  INDEX `serial_id`(`serial_id` ASC) USING BTREE,
  CONSTRAINT `fk_transferserial_serial` FOREIGN KEY (`serial_id`) REFERENCES `inventory_serials` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_transferserial_ticket` FOREIGN KEY (`transfer_ticket_id`) REFERENCES `transfer_tickets` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'Chi tiết danh sách các số Serial máy đang bị luân chuyển đi' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for transfer_tickets
-- ----------------------------
DROP TABLE IF EXISTS `transfer_tickets`;
CREATE TABLE `transfer_tickets`  (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Mã định danh phiếu điều chuyển kho (UUID)',
  `source_warehouse_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Khóa ngoại xác định kho xuất hàng đi (warehouses)',
  `destination_warehouse_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Khóa ngoại xác định kho đích nhận hàng đến (warehouses)',
  `admin_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Khóa ngoại chỉ định tài khoản ADMIN phê duyệt ra lệnh luân chuyển hàng (users)',
  `status` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Trạng thái vận chuyển: PENDING, IN_TRANSIT, COMPLETED, REJECTED',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Ngày lập lệnh luân chuyển',
  `order_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'Khóa ngoại ghi nhận nếu việc chuyển kho này nhằm phục vụ gom hàng cho một đơn đặt trực tuyến cụ thể',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT 'Thời điểm xóa mềm (Soft delete)',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `source_warehouse_id`(`source_warehouse_id` ASC) USING BTREE,
  INDEX `destination_warehouse_id`(`destination_warehouse_id` ASC) USING BTREE,
  INDEX `admin_id`(`admin_id` ASC) USING BTREE,
  INDEX `order_id`(`order_id` ASC) USING BTREE,
  CONSTRAINT `fk_transfer_admin` FOREIGN KEY (`admin_id`) REFERENCES `users` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_transfer_dst_wh` FOREIGN KEY (`destination_warehouse_id`) REFERENCES `warehouses` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_transfer_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT `fk_transfer_src_wh` FOREIGN KEY (`source_warehouse_id`) REFERENCES `warehouses` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'Phiếu luân chuyển hàng hóa nội bộ giữa các kho vật lý chi nhánh' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for users
-- ----------------------------
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users`  (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Mã định danh người dùng nội bộ hệ thống (UUID)',
  `keycloak_uuid` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Mã ID duy nhất đồng bộ từ máy chủ xác thực Keycloak bảo mật',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Tên tài khoản dùng để đăng nhập',
  `full_name` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Họ và tên của người dùng',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Địa chỉ email định danh',
  `avatar_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'Đường dẫn ảnh đại diện (Avatar) của người dùng',
  `phone_number` varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'Số điện thoại cá nhân',
  `role` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Vai trò của người dùng được đồng bộ từ Keycloak (ADMIN, STAFF, CUSTOMER)',
  `total_spent` decimal(15, 2) NOT NULL DEFAULT 0.00 COMMENT 'Tổng chi tiêu tích lũy',
  `rank_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'Khóa ngoại trỏ tới customer_ranks',
  `branch_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'Khóa ngoại chỉ định nơi làm việc nếu vai trò là STAFF để chặn quyền quản lý kho chéo',
  `gender` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'Giới tính (Male/Female/Other)',
  `date_of_birth` date NULL DEFAULT NULL COMMENT 'Ngày sinh của khách hàng',
  `to_province_id` int NULL DEFAULT NULL,
  `to_district_id` int NULL DEFAULT NULL COMMENT 'Mã Quận/Huyện đích (Dành cho API GHN)',
  `to_ward_code` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'Mã Phường/Xã đích (Dành cho API GHN)',
  `detailed_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'Địa chỉ chi tiết (Số nhà, tên đường...)',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT 'Thời điểm xóa mềm (Soft delete)',
  `is_active` tinyint(1) NULL DEFAULT 1,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `keycloak_uuid`(`keycloak_uuid` ASC) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE,
  UNIQUE INDEX `email`(`email` ASC) USING BTREE,
  INDEX `branch_id`(`branch_id` ASC) USING BTREE,
  INDEX `fk_users_rank`(`rank_id` ASC) USING BTREE,
  CONSTRAINT `fk_users_branch` FOREIGN KEY (`branch_id`) REFERENCES `branches` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT `fk_users_rank` FOREIGN KEY (`rank_id`) REFERENCES `customer_ranks` (`id`) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'Thông tin Tài khoản người dùng (Khách hàng & Nhân viên)' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for warehouses
-- ----------------------------
DROP TABLE IF EXISTS `warehouses`;
CREATE TABLE `warehouses`  (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Mã định danh kho vật lý (UUID)',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Tên gọi kho hàng (Ví dụ: Kho tổng, Kho chi nhánh 1, Kho chi nhánh 2)',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT 'Thời điểm xóa mềm (Soft delete)',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'Danh sách Kho hàng vật lý trong hệ thống' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for warranty_receipts
-- ----------------------------
DROP TABLE IF EXISTS `warranty_receipts`;
CREATE TABLE `warranty_receipts`  (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Mã định danh phiếu tiếp nhận máy sửa chữa (UUID)',
  `warranty_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Khóa ngoại liên kết tới thông tin thẻ bảo hành điện tử gốc của máy (electronic_warranties)',
  `claim_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'NORMAL_REPAIR',
  `receiver_staff_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'Khóa ngoại xác định NV tiếp nhận (NULL nếu khách gửi Online)',
  `defect_description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Mô tả tình trạng lỗi hư hỏng lúc khách bàn giao (Ví dụ: Máy chạy chậm 5 phút/ngày, hấp hơi nước)',
  `attached_images` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT 'Chuỗi mảng chứa các URL ảnh khách đính kèm chứng minh hỏng hóc',
  `repair_solution` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT 'Mô tả giải pháp kỹ thuật sửa chữa thực tế sau khi xử lý (Ví dụ: Lau dầu máy, thay gioăng chống nước đáy)',
  `processing_status` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Trạng thái xử lý bảo dưỡng: RECEIVING (Tiếp nhận), FIXING (Đang sửa), COMPLETED (Đã sửa xong chờ khách lấy)',
  `receipt_date` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Thời điểm lập phiếu nhận máy từ tay khách hàng',
  `repair_location` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'IN_STORE' COMMENT 'Địa điểm sửa: IN_STORE (Sửa tại cửa hàng), SEND_TO_BRAND (Chuyển lên trung tâm bảo hành của hãng)',
  `shipping_note` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT 'Lưu trữ mã vận đơn gửi đi hoặc ngày hẹn nhận lại từ trung tâm hãng quốc tế',
  `estimated_cost` decimal(15, 2) NULL DEFAULT 0.00 COMMENT 'Chi phí phát sinh dự kiến',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT 'Thời điểm xóa mềm (Soft delete)',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `warranty_id`(`warranty_id` ASC) USING BTREE,
  INDEX `receiver_staff_id`(`receiver_staff_id` ASC) USING BTREE,
  CONSTRAINT `fk_receipts_staff` FOREIGN KEY (`receiver_staff_id`) REFERENCES `users` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_receipts_warranty` FOREIGN KEY (`warranty_id`) REFERENCES `electronic_warranties` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'Phiếu tiếp nhận xử lý và nhật ký sửa chữa bảo hành đồng hồ' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for watch_types
-- ----------------------------
DROP TABLE IF EXISTS `watch_types`;
CREATE TABLE `watch_types`  (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Mã định danh phân loại giới tính (UUID)',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Tên phân loại (Ví dụ: Đồng hồ Nam, Đồng hồ Nữ, Đồng hồ Đôi)',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT 'Thời điểm xóa mềm (Soft delete)',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'Danh mục Phân loại đối tượng sử dụng (Nam/Nữ/Đôi)' ROW_FORMAT = Dynamic;

SET FOREIGN_KEY_CHECKS = 1;
