-- 用户表（核心字段）
CREATE TABLE user (
    user_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    phone VARCHAR(20) COMMENT '手机号',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 商品表（核心字段）
CREATE TABLE product (
    product_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '商品ID',
    product_name VARCHAR(100) NOT NULL COMMENT '商品名称',
    price DECIMAL(10,2) NOT NULL COMMENT '单价',
    status TINYINT DEFAULT 1 COMMENT '状态：0-下架 1-上架',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- 库存表（核心字段）
CREATE TABLE inventory (
    inventory_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '库存ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    stock INT NOT NULL DEFAULT 0 COMMENT '库存数量',
    version INT DEFAULT 0 COMMENT '版本号，用于乐观锁',
    FOREIGN KEY (product_id) REFERENCES product(product_id) ON DELETE CASCADE,
    UNIQUE KEY uk_product (product_id) COMMENT '商品唯一索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存表';

-- 订单表（核心字段）
CREATE TABLE `order` (
    order_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    total_amount DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
    status TINYINT NOT NULL COMMENT '状态：0-待付款 1-已付款 2-已发货 3-已完成 4-已取消',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (user_id) REFERENCES user(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 订单项表（核心字段）
CREATE TABLE order_item (
    item_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单项ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    quantity INT NOT NULL COMMENT '购买数量',
    price DECIMAL(10,2) NOT NULL COMMENT '购买单价',
    FOREIGN KEY (order_id) REFERENCES `order`(order_id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES product(product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单项表';

-- 秒杀活动表
CREATE TABLE seckill_activity (
    activity_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '秒杀活动ID',
    activity_name VARCHAR(100) NOT NULL COMMENT '活动名称',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    status TINYINT DEFAULT 0 COMMENT '状态：0-未开始 1-进行中 2-已结束',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='秒杀活动表';

-- 秒杀商品表
CREATE TABLE seckill_product (
    seckill_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '秒杀商品ID',
    activity_id BIGINT NOT NULL COMMENT '活动ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    seckill_price DECIMAL(10,2) NOT NULL COMMENT '秒杀价格',
    seckill_stock INT NOT NULL COMMENT '秒杀库存',
    limit_per_user INT DEFAULT 1 COMMENT '每人限购数量',
    sold_count INT DEFAULT 0 COMMENT '已售数量',
    version INT DEFAULT 0 COMMENT '版本号，用于乐观锁',
    FOREIGN KEY (activity_id) REFERENCES seckill_activity(activity_id),
    FOREIGN KEY (product_id) REFERENCES product(product_id),
    INDEX idx_activity_product (activity_id, product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='秒杀商品表';

-- 秒杀订单表
CREATE TABLE seckill_order (
    seckill_order_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '秒杀订单ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    seckill_id BIGINT NOT NULL COMMENT '秒杀商品ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    quantity INT NOT NULL COMMENT '购买数量',
    seckill_price DECIMAL(10,2) NOT NULL COMMENT '秒杀价格',
    total_amount DECIMAL(10,2) NOT NULL COMMENT '总金额',
    status TINYINT DEFAULT 0 COMMENT '状态：0-待付款 1-已付款 2-已取消',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (user_id) REFERENCES user(user_id),
    FOREIGN KEY (seckill_id) REFERENCES seckill_product(seckill_id),
    FOREIGN KEY (product_id) REFERENCES product(product_id),
    UNIQUE KEY uk_user_seckill (user_id, seckill_id) COMMENT '用户秒杀商品唯一索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='秒杀订单表';

-- 插入示例数据
INSERT INTO user (username, phone) VALUES
('张三', '13800138000'),
('李四', '13900139000'),
('王五', '13700137000');

INSERT INTO product (product_name, price, status) VALUES
('智能手机', 2999.00, 1),
('笔记本电脑', 5999.00, 1),
('无线耳机', 799.00, 1);

INSERT INTO inventory (product_id, stock) VALUES
(1, 50),
(2, 30),
(3, 100);

INSERT INTO `order` (user_id, total_amount, status) VALUES
(1, 2999.00, 1),
(2, 799.00, 0),
(3, 5999.00, 2);

INSERT INTO order_item (order_id, product_id, quantity, price) VALUES
(1, 1, 1, 2999.00),
(2, 3, 1, 799.00),
(3, 2, 1, 5999.00);

-- 插入秒杀示例数据
INSERT INTO seckill_activity (activity_name, start_time, end_time, status) VALUES
('双十一秒杀', '2025-11-11 00:00:00', '2025-11-11 23:59:59', 1),
('年末大促', '2025-12-31 10:00:00', '2025-12-31 12:00:00', 0);

INSERT INTO seckill_product (activity_id, product_id, seckill_price, seckill_stock, limit_per_user) VALUES
(1, 1, 1999.00, 10, 1),  -- 智能手机秒杀价1999，库存10台
(1, 2, 4999.00, 5, 1),   -- 笔记本电脑秒杀价4999，库存5台
(1, 3, 399.00, 20, 2);   -- 无线耳机秒杀价399，库存20个，每人限购2个

-- 核心索引
CREATE INDEX idx_order_user ON `order`(user_id);
CREATE INDEX idx_order_status ON `order`(status);
CREATE INDEX idx_item_order ON order_item(order_id);
CREATE INDEX idx_user_phone ON user(phone);

-- 秒杀相关索引
CREATE INDEX idx_seckill_activity_time ON seckill_activity(start_time, end_time);
CREATE INDEX idx_seckill_product_activity ON seckill_product(activity_id);
CREATE INDEX idx_seckill_order_user ON seckill_order(user_id);
CREATE INDEX idx_seckill_order_time ON seckill_order(create_time);
