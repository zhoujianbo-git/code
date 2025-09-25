-- 订单查询性能优化SQL脚本
-- 为订单表添加索引以提高查询性能

-- 1. 状态查询索引
CREATE INDEX idx_orders_status ON orders(status);

-- 2. 客户ID查询索引
CREATE INDEX idx_orders_customer_id ON orders(customer_id);

-- 3. 代取员ID查询索引
CREATE INDEX idx_orders_courier_id ON orders(courier_id);

-- 4. 快递类型ID查询索引
CREATE INDEX idx_orders_type_id ON orders(type_id);

-- 5. 创建时间查询索引（用于时间范围查询和排序）
CREATE INDEX idx_orders_created_at ON orders(created_at);

-- 6. 更新时间查询索引
CREATE INDEX idx_orders_updated_at ON orders(updated_at);

-- 7. 复合索引：状态+创建时间（常用组合查询）
CREATE INDEX idx_orders_status_created_at ON orders(status, created_at);

-- 8. 复合索引：客户ID+状态+创建时间（用户查看自己的订单）
CREATE INDEX idx_orders_customer_status_created ON orders(customer_id, status, created_at);

-- 9. 复合索引：代取员ID+状态+创建时间（代取员查看订单）
CREATE INDEX idx_orders_courier_status_created ON orders(courier_id, status, created_at);

-- 10. 取件码查询索引（用于搜索功能）
CREATE INDEX idx_orders_pickup_code ON orders(pickup_code);

-- 11. 取件地点查询索引（用于搜索功能）
CREATE INDEX idx_orders_pickup_location ON orders(pickup_location);

-- 12. 全文搜索索引（用于描述字段搜索，MySQL 5.7+）
-- 注意：这个索引可能会影响插入性能，根据实际需求决定是否创建
-- CREATE FULLTEXT INDEX idx_orders_description_fulltext ON orders(description);

-- 13. 奖励金额索引（用于按金额排序）
CREATE INDEX idx_orders_reward ON orders(reward);

-- 查看索引使用情况的查询语句（用于性能监控）
-- SHOW INDEX FROM orders;

-- 分析查询性能的示例语句
-- EXPLAIN SELECT * FROM orders WHERE status = 'PENDING' ORDER BY created_at DESC LIMIT 10;
-- EXPLAIN SELECT * FROM orders WHERE customer_id = 1 AND status = 'COMPLETED' ORDER BY created_at DESC;
-- EXPLAIN SELECT * FROM orders WHERE created_at BETWEEN '2024-01-01' AND '2024-12-31' ORDER BY created_at DESC;

-- 注意事项：
-- 1. 索引会占用额外的存储空间
-- 2. 索引会影响INSERT、UPDATE、DELETE的性能
-- 3. 应该根据实际的查询模式和数据量来决定创建哪些索引
-- 4. 定期监控索引的使用情况，删除不必要的索引
-- 5. 对于小表（少于1000行），索引的效果可能不明显