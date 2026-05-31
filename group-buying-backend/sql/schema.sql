-- ============================================
-- 社区团购系统 - 完整建表脚本
-- ============================================

CREATE DATABASE IF NOT EXISTS group_buying DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE group_buying;

-- ----------------------------
-- 角色表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(50) NOT NULL COMMENT '角色名称',
    `code` VARCHAR(50) NOT NULL COMMENT '角色编码: USER/LEADER/ADMIN',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- ----------------------------
-- 用户角色关联表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `user_role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_role` (`user_id`, `role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- ----------------------------
-- 用户表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0禁用, 1启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ----------------------------
-- 分类表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `icon` VARCHAR(255) DEFAULT NULL COMMENT '分类图标',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0禁用, 1启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

-- ----------------------------
-- 商品表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `product` (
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

-- ----------------------------
-- 商品图片表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `product_image` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `image_url` VARCHAR(255) NOT NULL COMMENT '图片URL',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品图片表';

-- ----------------------------
-- 购物车表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `cart` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `quantity` INT NOT NULL DEFAULT 1 COMMENT '数量',
    `checked` TINYINT DEFAULT 1 COMMENT '选中: 0未选中, 1选中',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';

-- ----------------------------
-- 收货地址表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `address` (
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

-- ----------------------------
-- 团长信息表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `leader_info` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
    `id_card` VARCHAR(20) DEFAULT NULL COMMENT '身份证号',
    `community_name` VARCHAR(100) DEFAULT NULL COMMENT '社区名称',
    `address` VARCHAR(255) DEFAULT NULL COMMENT '详细地址',
    `reason` VARCHAR(500) DEFAULT NULL COMMENT '申请理由',
    `commission_rate` DECIMAL(5,4) DEFAULT 0.0500 COMMENT '佣金比例',
    `community_range` VARCHAR(255) DEFAULT NULL COMMENT '社区范围',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0待审核, 1通过, 2拒绝',
    `reject_reason` VARCHAR(255) DEFAULT NULL COMMENT '拒绝原因',
    `apply_time` DATETIME DEFAULT NULL COMMENT '申请时间',
    `audit_time` DATETIME DEFAULT NULL COMMENT '审核时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='团长信息表';

-- ----------------------------
-- 拼团订单表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `group_order` (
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
    KEY `idx_group_order_expire` (`expire_time`),
    KEY `idx_group_order_activity` (`activity_id`),
    KEY `idx_group_order_product` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拼团订单表';

-- ----------------------------
-- 订单表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `order_info` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `order_no` VARCHAR(30) NOT NULL COMMENT '订单号',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `leader_id` BIGINT DEFAULT NULL COMMENT '团长ID',
    `group_order_id` BIGINT DEFAULT NULL COMMENT '拼团订单ID',
    `total_amount` DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
    `pay_amount` DECIMAL(10,2) DEFAULT NULL COMMENT '实付金额',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0待支付, 1已支付, 2已接单, 3已发货, 4待自提, 5已完成, 6已取消, 7退款中, 8已退款',
    `receiver_name` VARCHAR(50) DEFAULT NULL COMMENT '收货人',
    `receiver_phone` VARCHAR(20) DEFAULT NULL COMMENT '收货电话',
    `receiver_address` VARCHAR(255) DEFAULT NULL COMMENT '收货地址',
    `pickup_point` VARCHAR(255) DEFAULT NULL COMMENT '自提点',
    `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
    `tracking_no` VARCHAR(100) DEFAULT NULL COMMENT '物流单号',
    `tracking_company` VARCHAR(50) DEFAULT NULL COMMENT '物流公司',
    `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- ----------------------------
-- 订单明细表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `order_item` (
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

-- ----------------------------
-- 支付记录表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `payment_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `pay_type` TINYINT DEFAULT 1 COMMENT '支付方式: 1微信, 2支付宝',
    `amount` DECIMAL(10,2) NOT NULL COMMENT '支付金额',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0待支付, 1成功, 2失败',
    `transaction_no` VARCHAR(64) DEFAULT NULL COMMENT '交易流水号',
    `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付记录表';

-- ----------------------------
-- 库存表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `inventory` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `quantity` INT NOT NULL DEFAULT 0 COMMENT '库存数量',
    `warning_threshold` INT DEFAULT 10 COMMENT '预警阈值',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存表';

-- ----------------------------
-- 库存变动日志表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `inventory_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `change_type` TINYINT NOT NULL COMMENT '变动类型: 1扣减, 2回补, 3入库',
    `change_count` INT NOT NULL COMMENT '变动数量',
    `before_count` INT NOT NULL COMMENT '变动前数量',
    `after_count` INT NOT NULL COMMENT '变动后数量',
    `related_order_id` BIGINT DEFAULT NULL COMMENT '关联订单ID',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存变动日志表';

-- ----------------------------
-- 佣金表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `commission` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `leader_id` BIGINT NOT NULL COMMENT '团长ID',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `order_amount` DECIMAL(10,2) NOT NULL COMMENT '订单金额',
    `rate` DECIMAL(5,4) NOT NULL COMMENT '佣金比例',
    `amount` DECIMAL(10,2) NOT NULL COMMENT '佣金金额',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0待结算, 1已结算',
    `settle_time` DATETIME DEFAULT NULL COMMENT '结算时间',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='佣金表';

-- ----------------------------
-- 活动表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `activity` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(100) NOT NULL COMMENT '活动名称',
    `type` TINYINT DEFAULT 1 COMMENT '活动类型: 1满减, 2折扣, 3优惠券',
    `rule_json` TEXT COMMENT '规则JSON',
    `start_time` DATETIME NOT NULL COMMENT '开始时间',
    `end_time` DATETIME NOT NULL COMMENT '结束时间',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0禁用, 1启用',
    `group_size` INT DEFAULT 2 COMMENT '拼团目标人数',
    `group_timeout_hours` INT DEFAULT 24 COMMENT '拼团超时时间(小时)',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动表';

-- ----------------------------
-- 优惠券表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `coupon` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `activity_id` BIGINT NOT NULL COMMENT '活动ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `type` TINYINT DEFAULT 1 COMMENT '类型: 1满减券, 2折扣券',
    `condition_amount` DECIMAL(10,2) DEFAULT NULL COMMENT '使用条件金额',
    `value` DECIMAL(10,2) NOT NULL COMMENT '优惠值',
    `is_used` TINYINT DEFAULT 0 COMMENT '是否使用: 0未使用, 1已使用',
    `expire_time` DATETIME DEFAULT NULL COMMENT '过期时间',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券表';

-- ----------------------------
-- 评价表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `review` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `rating` TINYINT NOT NULL COMMENT '评分: 1-5',
    `content` TEXT COMMENT '评价内容',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评价表';

-- ----------------------------
-- 通知表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `notification` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `type` VARCHAR(50) DEFAULT NULL COMMENT '通知类型',
    `title` VARCHAR(100) DEFAULT NULL COMMENT '标题',
    `content` TEXT COMMENT '内容',
    `is_read` TINYINT DEFAULT 0 COMMENT '是否已读: 0未读, 1已读',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知表';

-- ============================================
-- 初始化数据
-- ============================================

-- 初始化角色
INSERT INTO `role` (`name`, `code`) VALUES ('普通用户', 'USER') ON DUPLICATE KEY UPDATE `name`='普通用户';
INSERT INTO `role` (`name`, `code`) VALUES ('团长', 'LEADER') ON DUPLICATE KEY UPDATE `name`='团长';
INSERT INTO `role` (`name`, `code`) VALUES ('管理员', 'ADMIN') ON DUPLICATE KEY UPDATE `name`='管理员';
