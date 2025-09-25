-- 为orders表添加courier_id字段
-- 代取员ID字段，用于关联代取员信息

ALTER TABLE orders 
ADD COLUMN courier_id INT COMMENT '代取员ID';

-- 可选：如果需要添加外键约束（假设存在users表且代取员也是用户）
-- ALTER TABLE orders 
-- ADD CONSTRAINT fk_orders_courier_id 
-- FOREIGN KEY (courier_id) REFERENCES users(user_id);

-- 可选：为courier_id字段添加索引以提高查询性能
CREATE INDEX idx_orders_courier_id ON orders(courier_id);