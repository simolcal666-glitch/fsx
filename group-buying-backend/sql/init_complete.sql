-- 删除并重新创建数据库
DROP DATABASE IF EXISTS group_buying;
CREATE DATABASE group_buying DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE group_buying;

-- 角色表
CREATE TABLE `role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(50) NOT NULL COMMENT '角色名称',
    `code` VARCHAR(50) NOT NULL COMMENT '角色编码: USER/LEADER/ADMIN',
    `description` VARCHAR(200),
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 用户角色关联表
CREATE TABLE `user_role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_role` (`user_id`, `role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 用户表
CREATE TABLE `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像',
    `real_name` VARCHAR(50),
    `gender` INT DEFAULT 0,
    `email` VARCHAR(100),
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0禁用, 1启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 分类表
CREATE TABLE `category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `icon` VARCHAR(255) DEFAULT NULL COMMENT '分类图标',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0禁用, 1启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

-- 商品表
CREATE TABLE `product` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `category_id` BIGINT NOT NULL COMMENT '分类ID',
    `name` VARCHAR(100) NOT NULL COMMENT '商品名称',
    `description` TEXT COMMENT '商品描述',
    `original_price` DECIMAL(10,2) NOT NULL COMMENT '原价',
    `group_price` DECIMAL(10,2) NOT NULL COMMENT '团购价',
    `stock` INT DEFAULT 0 COMMENT '库存',
    `sales` INT DEFAULT 0 COMMENT '销量',
    `unit` VARCHAR(20) DEFAULT NULL COMMENT '单位',
    `main_image` VARCHAR(255) DEFAULT NULL COMMENT '主图',
    `images` TEXT COMMENT '图片列表(JSON)',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0下架, 1上架',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- 商品图片表
CREATE TABLE `product_image` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `image_url` VARCHAR(255) NOT NULL COMMENT '图片URL',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `is_main` INT DEFAULT 0,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品图片表';

-- 购物车表
CREATE TABLE `cart` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `quantity` INT NOT NULL DEFAULT 1 COMMENT '数量',
    `checked` TINYINT DEFAULT 1 COMMENT '选中: 0未选中, 1选中',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';

-- 收货地址表
CREATE TABLE `address` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `receiver_name` VARCHAR(50) NOT NULL COMMENT '收货人',
    `receiver_phone` VARCHAR(20) NOT NULL COMMENT '收货电话',
    `province` VARCHAR(50) DEFAULT NULL COMMENT '省',
    `city` VARCHAR(50) DEFAULT NULL COMMENT '市',
    `district` VARCHAR(50) DEFAULT NULL COMMENT '区',
    `detail_address` VARCHAR(255) DEFAULT NULL COMMENT '详细地址',
    `is_default` TINYINT DEFAULT 0 COMMENT '默认: 0否, 1是',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收货地址表';

-- 团长信息表
CREATE TABLE `leader_info` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `real_name` VARCHAR(50),
    `id_card` VARCHAR(20),
    `community_name` VARCHAR(100),
    `address` VARCHAR(255),
    `reason` VARCHAR(500),
    `commission_rate` DECIMAL(5,2),
    `community_range` VARCHAR(255),
    `status` INT DEFAULT 0,
    `reject_reason` VARCHAR(500),
    `apply_time` DATETIME,
    `audit_time` DATETIME,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='团长信息表';

-- 拼团订单表
CREATE TABLE `group_order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `group_no` VARCHAR(50) NOT NULL COMMENT '拼团编号',
    `activity_id` BIGINT NOT NULL COMMENT '团购活动ID',
    `product_id` BIGINT NOT NULL COMMENT '拼团商品ID',
    `creator_id` BIGINT NOT NULL COMMENT '开团用户ID',
    `leader_id` BIGINT DEFAULT NULL COMMENT '团长ID',
    `target_count` INT NOT NULL DEFAULT 2 COMMENT '目标人数',
    `current_count` INT NOT NULL DEFAULT 1 COMMENT '当前人数',
    `status` INT NOT NULL DEFAULT 0 COMMENT '0拼团中/1成功/2失败',
    `expire_time` DATETIME NOT NULL COMMENT '过期时间',
    `success_time` DATETIME DEFAULT NULL COMMENT '成团时间',
    `fail_time` DATETIME DEFAULT NULL COMMENT '失败时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_group_order_status` (`status`),
    KEY `idx_group_order_expire` (`expire_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拼团订单表';

-- 订单表
CREATE TABLE `order_info` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `order_no` VARCHAR(30) NOT NULL COMMENT '订单号',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `leader_id` BIGINT DEFAULT NULL COMMENT '团长ID',
    `group_order_id` BIGINT DEFAULT NULL COMMENT '拼团订单ID',
    `total_amount` DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
    `pay_amount` DECIMAL(10,2) DEFAULT NULL COMMENT '实付金额',
    `status` TINYINT DEFAULT 0 COMMENT '状态',
    `receiver_name` VARCHAR(50) DEFAULT NULL COMMENT '收货人',
    `receiver_phone` VARCHAR(20) DEFAULT NULL COMMENT '收货电话',
    `receiver_address` VARCHAR(255) DEFAULT NULL COMMENT '收货地址',
    `pickup_point` VARCHAR(255) DEFAULT NULL COMMENT '自提点',
    `pickup_point_id` BIGINT,
    `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
    `tracking_no` VARCHAR(100) DEFAULT NULL COMMENT '物流单号',
    `tracking_company` VARCHAR(50) DEFAULT NULL COMMENT '物流公司',
    `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间',
    `complete_time` DATETIME,
    `payment_id` BIGINT,
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 订单明细表
CREATE TABLE `order_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `product_name` VARCHAR(100) DEFAULT NULL COMMENT '商品名称',
    `product_image` VARCHAR(255) DEFAULT NULL COMMENT '商品图片',
    `price` DECIMAL(10,2) NOT NULL COMMENT '单价',
    `quantity` INT NOT NULL COMMENT '数量',
    `total_price` DECIMAL(10,2) NOT NULL COMMENT '小计',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';

-- 支付记录表
CREATE TABLE `payment_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `user_id` BIGINT NOT NULL,
    `pay_type` TINYINT DEFAULT 1 COMMENT '支付方式',
    `amount` DECIMAL(10,2) NOT NULL COMMENT '支付金额',
    `status` TINYINT DEFAULT 0 COMMENT '状态',
    `transaction_id` VARCHAR(100) COMMENT '交易流水号',
    `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付记录表';

-- 库存表
CREATE TABLE `inventory` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `stock` INT DEFAULT 0 COMMENT '库存数量',
    `locked_stock` INT DEFAULT 0 COMMENT '锁定库存',
    `warning_stock` INT DEFAULT 10 COMMENT '预警阈值',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存表';

-- 库存变动日志表
CREATE TABLE `inventory_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `order_id` BIGINT,
    `change_type` TINYINT NOT NULL COMMENT '变动类型',
    `quantity` INT NOT NULL COMMENT '变动数量',
    `before_stock` INT NOT NULL COMMENT '变动前数量',
    `after_stock` INT NOT NULL COMMENT '变动后数量',
    `remark` VARCHAR(500),
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存变动日志表';

-- 佣金表
CREATE TABLE `commission` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '团长ID',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `order_amount` DECIMAL(10,2) NOT NULL COMMENT '订单金额',
    `rate` DECIMAL(5,2) NOT NULL COMMENT '佣金比例',
    `amount` DECIMAL(10,2) NOT NULL COMMENT '佣金金额',
    `type` INT DEFAULT 1,
    `status` TINYINT DEFAULT 0 COMMENT '状态',
    `settle_time` DATETIME DEFAULT NULL COMMENT '结算时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='佣金表';

-- 活动表
CREATE TABLE `activity` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(100) NOT NULL COMMENT '活动名称',
    `type` TINYINT DEFAULT 1 COMMENT '活动类型',
    `description` VARCHAR(1000),
    `rule_json` TEXT COMMENT '规则JSON',
    `start_time` DATETIME NOT NULL COMMENT '开始时间',
    `end_time` DATETIME NOT NULL COMMENT '结束时间',
    `status` TINYINT DEFAULT 1 COMMENT '状态',
    `group_size` INT DEFAULT 2 COMMENT '拼团目标人数',
    `group_timeout_hours` INT DEFAULT 24 COMMENT '拼团超时时间(小时)',
    `discount_type` INT,
    `discount_value` DECIMAL(10,2),
    `min_amount` DECIMAL(10,2),
    `max_discount` DECIMAL(10,2),
    `total_count` INT,
    `used_count` INT DEFAULT 0,
    `banner_image` VARCHAR(500),
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动表';

-- 活动商品关联表
CREATE TABLE `activity_product` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `activity_id` BIGINT NOT NULL,
    `product_id` BIGINT NOT NULL,
    `activity_price` DECIMAL(10,2),
    `limit_count` INT,
    `sort_order` INT DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动商品关联表';

-- 优惠券表
CREATE TABLE `coupon` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(100) NOT NULL,
    `type` INT NOT NULL,
    `min_amount` DECIMAL(10,2),
    `discount_amount` DECIMAL(10,2),
    `discount_rate` DECIMAL(5,2),
    `total_count` INT,
    `used_count` INT DEFAULT 0,
    `start_time` DATETIME,
    `end_time` DATETIME,
    `status` INT DEFAULT 1,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券表';

-- 用户优惠券表
CREATE TABLE `user_coupon` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `coupon_id` BIGINT NOT NULL,
    `order_id` BIGINT,
    `status` INT DEFAULT 0,
    `use_time` DATETIME,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户优惠券表';

-- 评价表
CREATE TABLE `review` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `rating` TINYINT NOT NULL COMMENT '评分: 1-5',
    `content` TEXT COMMENT '评价内容',
    `images` TEXT,
    `is_anonymous` INT DEFAULT 0,
    `status` INT DEFAULT 1,
    `reply` VARCHAR(1000),
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评价表';

-- 通知表
CREATE TABLE `notification` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `type` INT DEFAULT 1 COMMENT '通知类型',
    `title` VARCHAR(200) DEFAULT NULL COMMENT '标题',
    `content` TEXT COMMENT '内容',
    `is_read` TINYINT DEFAULT 0 COMMENT '是否已读',
    `related_id` BIGINT,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知表';

-- ============================================
-- 初始化数据
-- ============================================

-- 初始化角色
INSERT INTO `role` (`name`, `code`, `description`) VALUES ('普通用户', 'USER', '普通消费者');
INSERT INTO `role` (`name`, `code`, `description`) VALUES ('团长', 'LEADER', '社区团长');
INSERT INTO `role` (`name`, `code`, `description`) VALUES ('管理员', 'ADMIN', '系统管理员');

-- 管理员账号（密码: admin123）
INSERT INTO `user` (username, password, nickname, phone, status, create_time, update_time)
VALUES ('admin', '$2a$10$moFUd2Bp/DIKsWOSDD7.6e1.laST0qHzPk92TDntOf6HEeIS8OZOu', '系统管理员', '13800000000', 1, NOW(), NOW());

-- 管理员角色关联
INSERT INTO `user_role` (user_id, role_id) VALUES (1, 3);

-- 普通用户账号（密码: 123456）
INSERT INTO `user` (username, password, nickname, phone, status, create_time, update_time)
VALUES ('user1', '$2a$10$Vq8oC5KQV2otzx6gX5WGwuBajODPO.C6Blyq2pk35kIyTCHuxx0j6', '小明', '13800000001', 1, NOW(), NOW());
INSERT INTO `user_role` (user_id, role_id) VALUES (2, 1);

-- 默认分类
INSERT INTO `category` (name, icon, sort_order, status, create_time, update_time)
VALUES ('新鲜水果', 'fruit', 1, 1, NOW(), NOW());
INSERT INTO `category` (name, icon, sort_order, status, create_time, update_time)
VALUES ('蔬菜生鲜', 'vegetable', 2, 1, NOW(), NOW());
INSERT INTO `category` (name, icon, sort_order, status, create_time, update_time)
VALUES ('粮油调味', 'oil', 3, 1, NOW(), NOW());
INSERT INTO `category` (name, icon, sort_order, status, create_time, update_time)
VALUES ('肉禽蛋奶', 'meat', 4, 1, NOW(), NOW());
INSERT INTO `category` (name, icon, sort_order, status, create_time, update_time)
VALUES ('休闲零食', 'snack', 5, 1, NOW(), NOW());

-- 示例商品
INSERT INTO `product` (category_id, name, description, original_price, group_price, stock, sales, unit, main_image, status, create_time, update_time)
VALUES (1, '红富士苹果 5斤装', '精选山东红富士，脆甜多汁，新鲜采摘', 29.90, 19.90, 500, 128, '箱', '/uploads/apple.jpg', 1, NOW(), NOW());

INSERT INTO `product` (category_id, name, description, original_price, group_price, stock, sales, unit, main_image, status, create_time, update_time)
VALUES (1, '海南芒果 3斤装', '金煌芒果，香甜软糯，自然成熟', 39.90, 29.90, 300, 86, '箱', '/uploads/mango.jpg', 1, NOW(), NOW());

INSERT INTO `product` (category_id, name, description, original_price, group_price, stock, sales, unit, main_image, status, create_time, update_time)
VALUES (2, '有机蔬菜大礼包', '6种时令蔬菜，新鲜直供，绿色有机', 45.00, 35.00, 200, 56, '份', '/uploads/vegetables.jpg', 1, NOW(), NOW());

INSERT INTO `product` (category_id, name, description, original_price, group_price, stock, sales, unit, main_image, status, create_time, update_time)
VALUES (4, '土鸡蛋 30枚装', '散养土鸡蛋，蛋黄饱满，营养丰富', 39.90, 29.90, 400, 203, '盒', '/uploads/eggs.jpg', 1, NOW(), NOW());

INSERT INTO `product` (category_id, name, description, original_price, group_price, stock, sales, unit, main_image, status, create_time, update_time)
VALUES (3, '东北大米 10斤装', '五常稻花香，颗粒饱满，米香浓郁', 58.00, 45.00, 600, 312, '袋', '/uploads/rice.jpg', 1, NOW(), NOW());

-- 库存
INSERT INTO `inventory` (product_id, stock, locked_stock, warning_stock, update_time)
VALUES (1, 500, 0, 50, NOW());
INSERT INTO `inventory` (product_id, stock, locked_stock, warning_stock, update_time)
VALUES (2, 300, 0, 30, NOW());
INSERT INTO `inventory` (product_id, stock, locked_stock, warning_stock, update_time)
VALUES (3, 200, 0, 20, NOW());
INSERT INTO `inventory` (product_id, stock, locked_stock, warning_stock, update_time)
VALUES (4, 400, 0, 40, NOW());
INSERT INTO `inventory` (product_id, stock, locked_stock, warning_stock, update_time)
VALUES (5, 600, 0, 60, NOW());
