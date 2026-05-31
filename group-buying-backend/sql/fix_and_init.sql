USE group_buying;

-- 修正库存表结构以匹配实体类
ALTER TABLE inventory 
DROP COLUMN IF EXISTS quantity,
DROP COLUMN IF EXISTS warning_threshold,
ADD COLUMN stock INT DEFAULT 0,
ADD COLUMN locked_stock INT DEFAULT 0,
ADD COLUMN warning_stock INT DEFAULT 10,
ADD COLUMN update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP;

-- 修正库存日志表结构
ALTER TABLE inventory_log 
DROP COLUMN IF EXISTS change_count,
DROP COLUMN IF EXISTS before_count,
DROP COLUMN IF EXISTS after_count,
DROP COLUMN IF EXISTS related_order_id,
ADD COLUMN order_id BIGINT,
ADD COLUMN quantity INT NOT NULL,
ADD COLUMN before_stock INT,
ADD COLUMN after_stock INT,
ADD COLUMN remark VARCHAR(500);

-- 修正角色表结构
ALTER TABLE role 
ADD COLUMN IF NOT EXISTS description VARCHAR(200),
ADD COLUMN IF NOT EXISTS create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
ADD COLUMN IF NOT EXISTS update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP;

-- 修正用户表结构
ALTER TABLE user 
ADD COLUMN IF NOT EXISTS real_name VARCHAR(50),
ADD COLUMN IF NOT EXISTS gender INT DEFAULT 0,
ADD COLUMN IF NOT EXISTS email VARCHAR(100);

-- 修正地址表结构
ALTER TABLE address 
MODIFY receiver_name VARCHAR(50) NOT NULL,
MODIFY receiver_phone VARCHAR(20) NOT NULL;

-- 修正团长信息表结构
ALTER TABLE leader_info 
MODIFY real_name VARCHAR(50),
MODIFY id_card VARCHAR(20),
MODIFY community_name VARCHAR(100),
MODIFY address VARCHAR(255),
MODIFY reason VARCHAR(500),
MODIFY commission_rate DECIMAL(5,2),
MODIFY community_range VARCHAR(255),
MODIFY status INT DEFAULT 0,
MODIFY reject_reason VARCHAR(500),
ADD COLUMN IF NOT EXISTS create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
ADD COLUMN IF NOT EXISTS update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP;

-- 修正活动表结构
ALTER TABLE activity 
ADD COLUMN IF NOT EXISTS description VARCHAR(1000),
ADD COLUMN IF NOT EXISTS banner_image VARCHAR(500),
ADD COLUMN IF NOT EXISTS discount_type INT,
ADD COLUMN IF NOT EXISTS discount_value DECIMAL(10,2),
ADD COLUMN IF NOT EXISTS min_amount DECIMAL(10,2),
ADD COLUMN IF NOT EXISTS max_discount DECIMAL(10,2),
ADD COLUMN IF NOT EXISTS total_count INT,
ADD COLUMN IF NOT EXISTS used_count INT DEFAULT 0;

-- 修正活动商品关联表（如果不存在则创建）
CREATE TABLE IF NOT EXISTS activity_product (
    id BIGINT NOT NULL AUTO_INCREMENT,
    activity_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    activity_price DECIMAL(10,2),
    limit_count INT,
    sort_order INT DEFAULT 0,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 修正优惠券表结构
ALTER TABLE coupon 
DROP COLUMN IF EXISTS activity_id,
DROP COLUMN IF EXISTS user_id,
DROP COLUMN IF EXISTS condition_amount,
DROP COLUMN IF EXISTS value,
DROP COLUMN IF EXISTS is_used,
ADD COLUMN IF NOT EXISTS type INT NOT NULL,
ADD COLUMN IF NOT EXISTS min_amount DECIMAL(10,2),
ADD COLUMN IF NOT EXISTS discount_amount DECIMAL(10,2),
ADD COLUMN IF NOT EXISTS discount_rate DECIMAL(5,2),
ADD COLUMN IF NOT EXISTS total_count INT,
ADD COLUMN IF NOT EXISTS used_count INT DEFAULT 0,
ADD COLUMN IF NOT EXISTS start_time DATETIME,
ADD COLUMN IF NOT EXISTS end_time DATETIME,
ADD COLUMN IF NOT EXISTS update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP;

-- 创建用户优惠券表
CREATE TABLE IF NOT EXISTS user_coupon (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    coupon_id BIGINT NOT NULL,
    order_id BIGINT,
    status INT DEFAULT 0,
    use_time DATETIME,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 修正评价表结构
ALTER TABLE review 
ADD COLUMN IF NOT EXISTS images TEXT,
ADD COLUMN IF NOT EXISTS is_anonymous INT DEFAULT 0,
ADD COLUMN IF NOT EXISTS status INT DEFAULT 1,
ADD COLUMN IF NOT EXISTS reply VARCHAR(1000),
ADD COLUMN IF NOT EXISTS update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP;

-- 修正通知表结构
ALTER TABLE notification 
MODIFY type INT DEFAULT 1,
ADD COLUMN IF NOT EXISTS related_id BIGINT,
ADD COLUMN IF NOT EXISTS create_time DATETIME DEFAULT CURRENT_TIMESTAMP;

-- 修正支付记录表结构
ALTER TABLE payment_record 
ADD COLUMN IF NOT EXISTS user_id BIGINT NOT NULL,
ADD COLUMN IF NOT EXISTS transaction_id VARCHAR(100),
ADD COLUMN IF NOT EXISTS update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP;

-- 修正订单表结构
ALTER TABLE order_info 
ADD COLUMN IF NOT EXISTS pickup_point_id BIGINT,
ADD COLUMN IF NOT EXISTS payment_id BIGINT;

-- ============================================
-- 初始化数据
-- ============================================

-- 先清空可能存在的旧数据
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE user_role;
TRUNCATE TABLE role;
TRUNCATE TABLE user;
SET FOREIGN_KEY_CHECKS = 1;

-- 初始化角色
INSERT INTO role (name, code, description) VALUES ('普通用户', 'USER', '普通消费者');
INSERT INTO role (name, code, description) VALUES ('团长', 'LEADER', '社区团长');
INSERT INTO role (name, code, description) VALUES ('管理员', 'ADMIN', '系统管理员');

-- 管理员账号（密码: admin123，BCrypt加密）
INSERT INTO user (username, password, nickname, phone, status, create_time, update_time)
VALUES ('admin', '$2a$10$moFUd2Bp/DIKsWOSDD7.6e1.laST0qHzPk92TDntOf6HEeIS8OZOu', '系统管理员', '13800000000', 1, NOW(), NOW());

-- 管理员角色关联
INSERT INTO user_role (user_id, role_id) VALUES (1, 3);

-- 普通用户账号（密码: 123456，BCrypt加密）
INSERT INTO user (username, password, nickname, phone, status, create_time, update_time)
VALUES ('user1', '$2a$10$Vq8oC5KQV2otzx6gX5WGwuBajODPO.C6Blyq2pk35kIyTCHuxx0j6', '小明', '13800000001', 1, NOW(), NOW());
INSERT INTO user_role (user_id, role_id) VALUES (2, 1);

-- 默认分类
INSERT INTO category (name, icon, sort_order, status, create_time, update_time)
VALUES ('新鲜水果', 'fruit', 1, 1, NOW(), NOW());
INSERT INTO category (name, icon, sort_order, status, create_time, update_time)
VALUES ('蔬菜生鲜', 'vegetable', 2, 1, NOW(), NOW());
INSERT INTO category (name, icon, sort_order, status, create_time, update_time)
VALUES ('粮油调味', 'oil', 3, 1, NOW(), NOW());
INSERT INTO category (name, icon, sort_order, status, create_time, update_time)
VALUES ('肉禽蛋奶', 'meat', 4, 1, NOW(), NOW());
INSERT INTO category (name, icon, sort_order, status, create_time, update_time)
VALUES ('休闲零食', 'snack', 5, 1, NOW(), NOW());

-- 示例商品
INSERT INTO product (category_id, name, description, original_price, group_price, stock, sales, unit, main_image, status, create_time, update_time)
VALUES (1, '红富士苹果 5斤装', '精选山东红富士，脆甜多汁，新鲜采摘', 29.90, 19.90, 500, 128, '箱', '/uploads/apple.jpg', 1, NOW(), NOW());

INSERT INTO product (category_id, name, description, original_price, group_price, stock, sales, unit, main_image, status, create_time, update_time)
VALUES (1, '海南芒果 3斤装', '金煌芒果，香甜软糯，自然成熟', 39.90, 29.90, 300, 86, '箱', '/uploads/mango.jpg', 1, NOW(), NOW());

INSERT INTO product (category_id, name, description, original_price, group_price, stock, sales, unit, main_image, status, create_time, update_time)
VALUES (2, '有机蔬菜大礼包', '6种时令蔬菜，新鲜直供，绿色有机', 45.00, 35.00, 200, 56, '份', '/uploads/vegetables.jpg', 1, NOW(), NOW());

INSERT INTO product (category_id, name, description, original_price, group_price, stock, sales, unit, main_image, status, create_time, update_time)
VALUES (4, '土鸡蛋 30枚装', '散养土鸡蛋，蛋黄饱满，营养丰富', 39.90, 29.90, 400, 203, '盒', '/uploads/eggs.jpg', 1, NOW(), NOW());

INSERT INTO product (category_id, name, description, original_price, group_price, stock, sales, unit, main_image, status, create_time, update_time)
VALUES (3, '东北大米 10斤装', '五常稻花香，颗粒饱满，米香浓郁', 58.00, 45.00, 600, 312, '袋', '/uploads/rice.jpg', 1, NOW(), NOW());

-- 库存
INSERT INTO inventory (product_id, stock, locked_stock, warning_stock, update_time)
VALUES (1, 500, 0, 50, NOW());
INSERT INTO inventory (product_id, stock, locked_stock, warning_stock, update_time)
VALUES (2, 300, 0, 30, NOW());
INSERT INTO inventory (product_id, stock, locked_stock, warning_stock, update_time)
VALUES (3, 200, 0, 20, NOW());
INSERT INTO inventory (product_id, stock, locked_stock, warning_stock, update_time)
VALUES (4, 400, 0, 40, NOW());
INSERT INTO inventory (product_id, stock, locked_stock, warning_stock, update_time)
VALUES (5, 600, 0, 60, NOW());
