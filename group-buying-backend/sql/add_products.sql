-- ============================================
-- 社区团购系统 - 丰富商品数据
-- ============================================

USE group_buying;

-- ============================================
-- 新鲜水果 (category_id = 1)
-- ============================================
INSERT INTO `product` (category_id, name, description, original_price, group_price, stock, sales, unit, main_image, status, create_time, update_time)
VALUES
(1, '新疆阿克苏苹果 5斤装', '冰糖心苹果，甜度高，果肉细腻，产地直发', 35.00, 25.90, 800, 256, '箱', '/uploads/apple-aksu.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(1, '四川攀枝花芒果 5斤装', '凯特芒，果肉厚实，香甜可口，自然成熟', 49.90, 38.80, 500, 189, '箱', '/uploads/mango-panzhihua.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(1, '广西百香果 3斤装', '紫香百香果，酸甜适中，维C丰富', 28.00, 19.90, 600, 342, '箱', '/uploads/passion-fruit.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(1, '云南褚橙 5斤装', '冰糖橙，皮薄多汁，甜而不腻', 58.00, 45.00, 400, 178, '箱', '/uploads/orange-chu.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(1, '陕西猕猴桃 5斤装', '徐香猕猴桃，果肉翠绿，酸甜可口', 42.00, 32.90, 350, 145, '箱', '/uploads/kiwi.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(1, '广东荔枝 3斤装', '桂味荔枝，肉厚核小，甜蜜多汁', 39.90, 29.90, 300, 267, '箱', '/uploads/lychee.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(1, '河北皇冠梨 5斤装', '赵县雪花梨，清甜润喉，汁水丰富', 25.00, 18.80, 500, 198, '箱', '/uploads/pear.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(1, '海南西瓜 1个装', '麒麟瓜，沙瓤多汁，清甜爽口', 35.00, 28.00, 200, 156, '个', '/uploads/watermelon.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- ============================================
-- 蔬菜生鲜 (category_id = 2)
-- ============================================
INSERT INTO `product` (category_id, name, description, original_price, group_price, stock, sales, unit, main_image, status, create_time, update_time)
VALUES
(2, '有机菠菜 500g', '当日采摘，叶片肥厚，富含铁质', 8.90, 6.50, 400, 312, '份', '/uploads/spinach.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, '新鲜西兰花 2颗装', '翠绿紧实，营养丰富，冷链配送', 15.00, 11.90, 350, 245, '份', '/uploads/broccoli.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, '本地番茄 3斤装', '自然成熟，酸甜可口，炒菜必备', 12.00, 8.90, 500, 389, '份', '/uploads/tomato.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, '精品黄瓜 2斤装', '脆嫩爽口，清甜多汁，新鲜直供', 9.90, 7.50, 400, 278, '份', '/uploads/cucumber.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, '紫皮大蒜 1斤装', '蒜香浓郁，个大饱满，厨房必备', 12.00, 9.90, 600, 198, '份', '/uploads/garlic.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, '生姜 500g', '老姜，辛辣浓郁，去腥提味', 10.00, 7.90, 500, 167, '份', '/uploads/ginger.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, '新鲜香菇 500g', '肉质厚实，香气浓郁，煲汤佳品', 15.00, 12.00, 300, 145, '份', '/uploads/mushroom.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, '土豆 5斤装', '黄心土豆，粉糯香甜，炖炒皆宜', 15.00, 11.90, 800, 456, '份', '/uploads/potato.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- ============================================
-- 粮油调味 (category_id = 3)
-- ============================================
INSERT INTO `product` (category_id, name, description, original_price, group_price, stock, sales, unit, main_image, status, create_time, update_time)
VALUES
(3, '金龙鱼调和油 5L', '一级大豆调和油，炒菜香，油烟少', 69.90, 59.90, 300, 234, '桶', '/uploads/cooking-oil.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, '海天特级酱油 1.9L', '酿造酱油，鲜味浓郁，凉拌炒菜皆宜', 28.00, 22.90, 500, 312, '瓶', '/uploads/soy-sauce.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, '山西老陈醋 500ml', '纯粮酿造，酸香醇厚，开胃消食', 15.00, 12.00, 400, 189, '瓶', '/uploads/vinegar.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, '泰国香米 10kg', '茉莉香米，米香浓郁，口感软糯', 89.00, 75.00, 200, 156, '袋', '/uploads/thai-rice.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, '五得利面粉 5kg', '高筋小麦粉，做面食劲道，适合包饺子', 35.00, 28.90, 400, 234, '袋', '/uploads/flour.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, '老干妈辣椒酱 280g', '豆豉辣椒酱，香辣开胃，下饭神器', 12.00, 9.90, 600, 445, '瓶', '/uploads/laoganma.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, '鲁花花生油 1.8L', '5S物理压榨，花生香浓，健康好油', 59.90, 49.90, 300, 178, '瓶', '/uploads/peanut-oil.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- ============================================
-- 肉禽蛋奶 (category_id = 4)
-- ============================================
INSERT INTO `product` (category_id, name, description, original_price, group_price, stock, sales, unit, main_image, status, create_time, update_time)
VALUES
(4, '黑猪肉五花肉 500g', '生态黑猪，肉质鲜嫩，肥瘦相间', 39.90, 32.90, 300, 234, '份', '/uploads/pork-belly.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, '新鲜鸡腿 1kg', '散养土鸡腿，肉质紧实，煲汤香浓', 28.00, 22.90, 400, 189, '份', '/uploads/chicken-leg.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, '内蒙古羊排 500g', '草原羊排，膻味轻，烤炖皆宜', 68.00, 55.00, 200, 123, '份', '/uploads/lamb-chop.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, '三文鱼刺身 250g', '挪威进口，新鲜空运，肉质细腻', 89.00, 75.00, 150, 98, '盒', '/uploads/salmon.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, '蒙牛纯牛奶 12盒装', '250ml×12，纯正奶香，营养早餐必备', 59.90, 49.90, 500, 345, '箱', '/uploads/milk.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, '伊利酸奶 12杯装', '原味酸奶，酸甜适中，助消化', 45.00, 38.90, 400, 267, '箱', '/uploads/yogurt.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, '鲜鸭蛋 20枚装', '散养鸭蛋，蛋黄流油，腌制佳品', 35.00, 28.00, 300, 156, '盒', '/uploads/duck-egg.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- ============================================
-- 休闲零食 (category_id = 5)
-- ============================================
INSERT INTO `product` (category_id, name, description, original_price, group_price, stock, sales, unit, main_image, status, create_time, update_time)
VALUES
(5, '三只松鼠坚果礼盒', '8袋混合坚果，每日坚果，营养美味', 128.00, 99.00, 300, 234, '盒', '/uploads/nuts-gift.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(5, '乐事薯片大包装 400g', '原味/番茄/黄瓜，酥脆可口，追剧必备', 25.00, 19.90, 500, 389, '袋', '/uploads/chips.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(5, '百草味牛肉干 200g', '手撕牛肉干，香辣/五香，越嚼越香', 45.00, 36.90, 400, 278, '袋', '/uploads/beef-jerky.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(5, '良品铺子辣条 500g', '经典辣条，麻辣鲜香，童年味道', 19.90, 15.90, 600, 456, '袋', '/uploads/lattiao.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(5, '徐福记沙琪玛 480g', '鸡蛋沙琪玛，松软香甜，早餐零食', 22.00, 18.50, 400, 198, '袋', '/uploads/sachima.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(5, '旺旺仙贝大礼包 500g', '米果零食，酥脆可口，分享装', 29.90, 24.90, 500, 312, '袋', '/uploads/want-want.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(5, '卫龙魔芋爽 360g', '香辣魔芋，低卡解馋，健康零食', 18.00, 14.90, 600, 389, '袋', '/uploads/konjac.jpg', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- ============================================
-- 添加库存记录
-- ============================================
INSERT INTO `inventory` (product_id, stock, locked_stock, warning_stock, update_time) VALUES
(6, 800, 0, 80, CURRENT_TIMESTAMP), (7, 500, 0, 50, CURRENT_TIMESTAMP),
(8, 600, 0, 60, CURRENT_TIMESTAMP), (9, 400, 0, 40, CURRENT_TIMESTAMP),
(10, 350, 0, 35, CURRENT_TIMESTAMP), (11, 300, 0, 30, CURRENT_TIMESTAMP),
(12, 500, 0, 50, CURRENT_TIMESTAMP), (13, 200, 0, 20, CURRENT_TIMESTAMP),
(14, 400, 0, 40, CURRENT_TIMESTAMP), (15, 350, 0, 35, CURRENT_TIMESTAMP),
(16, 500, 0, 50, CURRENT_TIMESTAMP), (17, 400, 0, 40, CURRENT_TIMESTAMP),
(18, 500, 0, 50, CURRENT_TIMESTAMP), (19, 600, 0, 60, CURRENT_TIMESTAMP),
(20, 500, 0, 50, CURRENT_TIMESTAMP), (21, 800, 0, 80, CURRENT_TIMESTAMP),
(22, 300, 0, 30, CURRENT_TIMESTAMP), (23, 500, 0, 50, CURRENT_TIMESTAMP),
(24, 400, 0, 40, CURRENT_TIMESTAMP), (25, 200, 0, 20, CURRENT_TIMESTAMP),
(26, 400, 0, 40, CURRENT_TIMESTAMP), (27, 500, 0, 50, CURRENT_TIMESTAMP),
(28, 300, 0, 30, CURRENT_TIMESTAMP), (29, 600, 0, 60, CURRENT_TIMESTAMP),
(30, 300, 0, 30, CURRENT_TIMESTAMP), (31, 400, 0, 40, CURRENT_TIMESTAMP),
(32, 200, 0, 20, CURRENT_TIMESTAMP), (33, 150, 0, 15, CURRENT_TIMESTAMP),
(34, 500, 0, 50, CURRENT_TIMESTAMP), (35, 400, 0, 40, CURRENT_TIMESTAMP),
(36, 300, 0, 30, CURRENT_TIMESTAMP), (37, 500, 0, 50, CURRENT_TIMESTAMP),
(38, 400, 0, 40, CURRENT_TIMESTAMP), (39, 500, 0, 50, CURRENT_TIMESTAMP),
(40, 600, 0, 60, CURRENT_TIMESTAMP);
