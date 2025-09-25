-- 迁移脚本：统一订单状态为大写格式并添加IN_DELIVERY状态
-- 执行日期：2025年1月
-- 说明：统一数据库和代码中的订单状态定义，所有状态使用大写格式

USE campus_delivery;

-- 第一步：更新现有数据，将小写状态转换为大写
UPDATE `orders` SET `status` = 'PENDING' WHERE `status` = 'pending';
UPDATE `orders` SET `status` = 'ACCEPTED' WHERE `status` = 'accepted';
UPDATE `orders` SET `status` = 'COMPLETED' WHERE `status` = 'completed';
UPDATE `orders` SET `status` = 'CANCELLED' WHERE `status` = 'cancelled';

-- 第二步：修改orders表的status字段，使用大写枚举值并添加IN_DELIVERY状态
ALTER TABLE `orders` 
MODIFY COLUMN `status` enum('PENDING','ACCEPTED','IN_DELIVERY','COMPLETED','CANCELLED') 
CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'PENDING';

-- 验证修改结果
DESCRIBE `orders`;

-- 检查数据迁移结果
SELECT status, COUNT(*) as count FROM `orders` GROUP BY status;