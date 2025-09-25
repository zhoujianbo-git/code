# 订单查询功能使用指南

## 功能概述

本系统提供了完整的订单查询功能，支持多种查询方式和性能优化措施。

## API接口列表

### 1. 基础订单查询

#### 1.1 获取订单详情
```
GET /api/orders/{orderId}
```

#### 1.2 获取订单列表（支持多条件查询）
```
GET /api/orders
```
支持的查询参数：
- `page`: 页码（默认1）
- `size`: 每页大小（默认10）
- `status`: 订单状态
- `customerId`: 客户ID
- `courierId`: 代取员ID
- `typeId`: 快递类型ID
- `startTime`: 开始时间（格式：yyyy-MM-dd HH:mm:ss）
- `endTime`: 结束时间（格式：yyyy-MM-dd HH:mm:ss）
- `keyword`: 关键词搜索（搜索描述和取件码）
- `pickupLocation`: 取件地点
- `pickupCode`: 取件码
- `sortBy`: 排序字段（createdAt/updatedAt/reward）
- `sortDirection`: 排序方向（asc/desc）

### 2. 专门查询接口

#### 2.1 按状态查询订单
```
GET /api/orders/status/{status}?page=1&size=10
```

#### 2.2 按用户查询订单
```
GET /api/orders/customer/{customerId}?page=1&size=10
```

#### 2.3 按代取员查询订单
```
GET /api/orders/courier/{courierId}?page=1&size=10
```

#### 2.4 按时间范围查询订单
```
GET /api/orders/time-range?startTime=2024-01-01 00:00:00&endTime=2024-12-31 23:59:59&page=1&size=10
```

#### 2.5 订单搜索
```
GET /api/orders/search?keyword=关键词&page=1&size=10
```

#### 2.6 获取订单统计信息
```
GET /api/orders/statistics?customerId=1
```

## 查询示例

### 1. 基础查询示例

```bash
# 获取第一页订单，每页10条
curl "http://localhost:8080/api/orders?page=1&size=10"

# 查询待接单状态的订单
curl "http://localhost:8080/api/orders?status=PENDING&page=1&size=10"

# 查询指定用户的订单
curl "http://localhost:8080/api/orders?customerId=1&page=1&size=10"
```

### 2. 时间范围查询示例

```bash
# 查询本月的订单
curl "http://localhost:8080/api/orders?startTime=2024-01-01 00:00:00&endTime=2024-01-31 23:59:59"

# 查询最近7天的订单
curl "http://localhost:8080/api/orders/time-range?startTime=2024-01-20 00:00:00&endTime=2024-01-27 23:59:59"
```

### 3. 搜索功能示例

```bash
# 按关键词搜索订单
curl "http://localhost:8080/api/orders/search?keyword=文件"

# 按取件码搜索
curl "http://localhost:8080/api/orders?pickupCode=ABC123"

# 按取件地点搜索
curl "http://localhost:8080/api/orders?pickupLocation=图书馆"
```

### 4. 排序查询示例

```bash
# 按创建时间降序排列
curl "http://localhost:8080/api/orders?sortBy=createdAt&sortDirection=desc"

# 按奖励金额升序排列
curl "http://localhost:8080/api/orders?sortBy=reward&sortDirection=asc"
```

## 性能优化措施

### 1. 数据库索引优化

系统已为以下字段创建了索引：
- 单字段索引：status, customer_id, courier_id, type_id, created_at, updated_at, pickup_code, pickup_location, reward
- 复合索引：
  - (status, created_at)
  - (customer_id, status, created_at)
  - (courier_id, status, created_at)

### 2. 缓存机制

- **订单详情缓存**：单个订单查询结果缓存30分钟
- **统计数据缓存**：订单统计信息缓存30分钟
- **缓存失效**：订单状态更新或取消时自动清除相关缓存

### 3. 分页优化

- 使用MyBatis-Plus分页插件
- 最大单页限制：1000条记录
- 开启count查询优化

### 4. 查询性能监控

- 自动监控查询执行时间
- 慢查询告警（>1秒）
- 性能日志记录

## 最佳实践

### 1. 查询优化建议

1. **使用索引字段查询**：优先使用已建立索引的字段进行查询
2. **合理设置分页大小**：建议每页10-50条记录
3. **避免全表扫描**：尽量添加查询条件
4. **使用时间范围查询**：对于大数据量，建议限制时间范围

### 2. 缓存使用建议

1. **频繁查询的订单**：单个订单详情会被缓存
2. **统计数据查询**：统计信息会被缓存，适合仪表板展示
3. **缓存失效**：订单状态变更时缓存会自动失效

### 3. 监控和调优

1. **查看慢查询日志**：关注执行时间超过1秒的查询
2. **监控缓存命中率**：通过Redis监控缓存效果
3. **定期分析查询模式**：根据实际使用情况调整索引策略

## 错误处理

### 常见错误码

- `ORDER_NOT_FOUND`: 订单不存在
- `INVALID_QUERY_PARAMS`: 查询参数无效
- `PAGE_SIZE_EXCEEDED`: 分页大小超出限制

### 参数验证

- 页码必须大于0
- 分页大小必须在1-1000之间
- 时间格式必须为：yyyy-MM-dd HH:mm:ss
- 状态值必须为有效的订单状态

## 性能指标

### 预期性能

- **单订单查询**：< 100ms（有缓存时 < 10ms）
- **分页查询**：< 500ms（10-50条记录）
- **统计查询**：< 1s（有缓存时 < 50ms）
- **搜索查询**：< 800ms

### 监控指标

- 查询响应时间
- 缓存命中率
- 数据库连接池使用率
- 慢查询频率