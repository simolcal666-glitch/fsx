-- 初始数据

-- 角色
INSERT INTO `role` (name, description) VALUES ('消费者', '普通消费者');
INSERT INTO `role` (name, description) VALUES ('团长', '社区团长');
INSERT INTO `role` (name, description) VALUES ('供应商', '商品供应商');
INSERT INTO `role` (name, description) VALUES ('管理员', '系统管理员');

-- 管理员账号（密码: admin123，BCrypt加密）
INSERT INTO `user` (username, password, nickname, phone, status, create_time, update_time)
VALUES ('admin', '$2a$10$moFUd2Bp/DIKsWOSDD7.6e1.laST0qHzPk92TDntOf6HEeIS8OZOu', '系统管理员', '13800000000', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 管理员角色
INSERT INTO `user_role` (user_id, role_id, create_time) VALUES (1, 4, CURRENT_TIMESTAMP);

-- 消费者账号（密码: 123456，BCrypt加密）
INSERT INTO `user` (username, password, nickname, phone, status, create_time, update_time)
VALUES ('user1', '$2a$10$Vq8oC5KQV2otzx6gX5WGwuBajODPO.C6Blyq2pk35kIyTCHuxx0j6', '小明', '13800000001', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO `user_role` (user_id, role_id, create_time) VALUES (2, 1, CURRENT_TIMESTAMP);

-- 默认分类
INSERT INTO `category` (name, icon, sort_order, status, create_time, update_time)
VALUES ('新鲜水果', 'fruit', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO `category` (name, icon, sort_order, status, create_time, update_time)
VALUES ('蔬菜生鲜', 'vegetable', 2, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO `category` (name, icon, sort_order, status, create_time, update_time)
VALUES ('粮油调味', 'oil', 3, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO `category` (name, icon, sort_order, status, create_time, update_time)
VALUES ('肉禽蛋奶', 'meat', 4, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO `category` (name, icon, sort_order, status, create_time, update_time)
VALUES ('休闲零食', 'snack', 5, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 示例商品
INSERT INTO `product` (category_id, name, description, original_price, group_price, stock, sales, unit, main_image, status, create_time, update_time)
VALUES (1, '红富士苹果 5斤装', '精选山东红富士，脆甜多汁，新鲜采摘', 29.90, 19.90, 500, 128, '箱', '/uploads/apple.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO `product` (category_id, name, description, original_price, group_price, stock, sales, unit, main_image, status, create_time, update_time)
VALUES (1, '海南芒果 3斤装', '金煌芒果，香甜软糯，自然成熟', 39.90, 29.90, 300, 86, '箱', '/uploads/mango.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO `product` (category_id, name, description, original_price, group_price, stock, sales, unit, main_image, status, create_time, update_time)
VALUES (2, '有机蔬菜大礼包', '6种时令蔬菜，新鲜直供，绿色有机', 45.00, 35.00, 200, 56, '份', '/uploads/vegetables.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO `product` (category_id, name, description, original_price, group_price, stock, sales, unit, main_image, status, create_time, update_time)
VALUES (4, '土鸡蛋 30枚装', '散养土鸡蛋，蛋黄饱满，营养丰富', 39.90, 29.90, 400, 203, '盒', '/uploads/eggs.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO `product` (category_id, name, description, original_price, group_price, stock, sales, unit, main_image, status, create_time, update_time)
VALUES (3, '东北大米 10斤装', '五常稻花香，颗粒饱满，米香浓郁', 58.00, 45.00, 600, 312, '袋', '/uploads/rice.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 库存
INSERT INTO `inventory` (product_id, stock, locked_stock, warning_stock, update_time)
VALUES (1, 500, 0, 50, CURRENT_TIMESTAMP);
INSERT INTO `inventory` (product_id, stock, locked_stock, warning_stock, update_time)
VALUES (2, 300, 0, 30, CURRENT_TIMESTAMP);
INSERT INTO `inventory` (product_id, stock, locked_stock, warning_stock, update_time)
VALUES (3, 200, 0, 20, CURRENT_TIMESTAMP);
INSERT INTO `inventory` (product_id, stock, locked_stock, warning_stock, update_time)
VALUES (4, 400, 0, 40, CURRENT_TIMESTAMP);
INSERT INTO `inventory` (product_id, stock, locked_stock, warning_stock, update_time)
VALUES (5, 600, 0, 60, CURRENT_TIMESTAMP);
