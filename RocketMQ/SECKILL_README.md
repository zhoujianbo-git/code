# RocketMQ 秒杀系统示例

基于RocketMQ消息队列的高并发秒杀系统，支持库存预减、异步订单处理和防重复购买。

## 系统架构

```
用户请求 -> 秒杀接口 -> Redis预减库存 -> RocketMQ异步消息 -> 订单处理
```

## 核心特性

- ✅ **高并发处理**: 使用Redis预减库存，避免数据库压力
- ✅ **异步订单**: RocketMQ异步处理订单创建，提升响应速度
- ✅ **防重复购买**: Redis记录用户参与状态
- ✅ **库存管理**: 实时库存查询和管理
- ✅ **消息可靠性**: RocketMQ保证消息不丢失

## 数据库设计

### 核心表结构
- `user` - 用户表
- `product` - 商品表  
- `seckill_activity` - 秒杀活动表
- `seckill_product` - 秒杀商品表
- `seckill_order` - 秒杀订单表

### 秒杀商品示例数据
- 智能手机: 原价¥2999 → 秒杀价¥1999 (库存10台)
- 笔记本电脑: 原价¥5999 → 秒杀价¥4999 (库存5台)  
- 无线耳机: 原价¥799 → 秒杀价¥399 (库存20个，限购2个)

## 环境要求

1. **RocketMQ**: NameServer + Broker
2. **Redis**: 用于库存缓存和防重复
3. **MySQL**: 存储业务数据
4. **Java 17**: Spring Boot 3.x

## 快速启动

### 1. 启动依赖服务
```bash
# 启动RocketMQ NameServer
nohup sh mqnamesrv &

# 启动RocketMQ Broker  
nohup sh mqbroker -n localhost:9876 &

# 启动Redis
redis-server

# 启动MySQL
mysql -u root -p
```

### 2. 初始化数据库
```sql
-- 执行SQL脚本
source src/main/sql/order_system_with_user.sql
```

### 3. 启动Spring Boot应用
```bash
mvn spring-boot:run
```

### 4. 初始化秒杀库存
```bash
curl -X POST "http://localhost:8081/api/seckill/init-stock"
```

## API接口说明

### 获取秒杀商品列表
```bash
GET http://localhost:8081/api/seckill/products

# 响应示例
{
  "success": true,
  "data": [
    {
      "seckillId": 1,
      "productName": "智能手机",
      "seckillPrice": 1999.00,
      "originalPrice": 2999.00,
      "seckillStock": 10,
      "limitPerUser": 1
    }
  ]
}
```

### 秒杀购买接口
```bash
# 方式1: JSON请求
POST http://localhost:8081/api/seckill/buy
Content-Type: application/json

{
  "userId": 1,
  "seckillId": 1,
  "quantity": 1
}

# 方式2: 表单请求
POST http://localhost:8081/api/seckill/quick-buy?userId=1&seckillId=1&quantity=1
```

### 查询库存
```bash
GET http://localhost:8081/api/seckill/stock/1

# 响应示例
{
  "success": true,
  "seckillId": 1,
  "currentStock": 8,
  "message": "获取库存成功"
}
```

## 高并发测试

### 使用curl进行并发测试
```bash
# 模拟100个用户同时秒杀
for i in {1..100}; do
  curl -X POST "http://localhost:8081/api/seckill/quick-buy?userId=$i&seckillId=1&quantity=1" &
done
wait
```

### 使用JMeter压测
1. 创建线程组：1000线程，1秒启动
2. 添加HTTP请求：POST /api/seckill/quick-buy
3. 参数化用户ID：${__counter()}
4. 查看聚合报告

## 业务流程

### 秒杀流程
1. **参数校验**: 检查用户ID、商品ID、数量
2. **重复检查**: Redis检查用户是否已参与
3. **库存预减**: Redis原子操作减库存
4. **发送消息**: RocketMQ异步消息
5. **返回结果**: 立即返回"请求已提交"

### 订单处理流程
1. **消费消息**: RocketMQ消费者接收消息
2. **创建订单**: 异步创建秒杀订单
3. **更新状态**: 订单状态设为待付款
4. **异常处理**: 失败重试机制

## 核心配置

### RocketMQ配置
```properties
rocketmq.nameserver.address=localhost:9876
rocketmq.producer.group=default_producer_group
```

### Redis配置
```properties
spring.data.redis.host=localhost
spring.data.redis.port=6379
spring.data.redis.database=0
```

## 监控指标

### 关键指标
- **QPS**: 每秒请求数
- **库存准确性**: Redis vs 数据库库存对比
- **消息延迟**: RocketMQ消息处理时间
- **成功率**: 秒杀成功/总请求

### 日志监控
```bash
# 查看秒杀请求日志
tail -f logs/spring.log | grep "秒杀请求已提交"

# 查看订单创建日志  
tail -f logs/spring.log | grep "秒杀订单创建成功"
```

## 性能优化建议

1. **Redis集群**: 使用Redis Cluster提升性能
2. **数据库分片**: 按用户ID分片订单表
3. **CDN加速**: 静态资源CDN加速
4. **限流熔断**: 接入Sentinel限流
5. **缓存预热**: 提前加载热点数据

## 常见问题

### Q: 库存超卖怎么办？
A: 系统使用Redis原子操作预减库存，确保不会超卖

### Q: 消息丢失怎么处理？
A: RocketMQ支持消息持久化和重试机制

### Q: 如何处理重复请求？
A: Redis记录用户参与状态，5分钟内禁止重复参与

### Q: 系统如何扩容？
A: 支持水平扩展，增加消费者实例即可

## 扩展功能

- [ ] 支付集成
- [ ] 订单超时取消
- [ ] 库存回补机制
- [ ] 实时监控大屏
- [ ] 用户行为分析