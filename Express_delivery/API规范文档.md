# 校园快递代取系统 - API规范文档

## 1. API设计原则

### 1.1 RESTful设计
- 使用标准HTTP方法（GET、POST、PUT、DELETE）
- 资源导向的URL设计
- 无状态设计
- 统一的响应格式

### 1.2 命名规范
- URL使用小写字母和连字符
- 资源名称使用复数形式
- 版本控制：`/api/v1/`

### 1.3 HTTP状态码
- 200：请求成功
- 201：创建成功
- 400：请求参数错误
- 401：未授权
- 403：禁止访问
- 404：资源不存在
- 500：服务器内部错误

## 2. 统一响应格式

### 2.1 成功响应格式
```json
{
  "code": 200,
  "message": "success",
  "data": {
    // 具体数据
  },
  "timestamp": "2024-01-01T12:00:00Z"
}
```

### 2.2 错误响应格式
```json
{
  "code": 400,
  "message": "参数错误",
  "error": "详细错误信息",
  "timestamp": "2024-01-01T12:00:00Z"
}
```

### 2.3 分页响应格式
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "list": [],
    "pagination": {
      "page": 1,
      "size": 10,
      "total": 100,
      "pages": 10
    }
  },
  "timestamp": "2024-01-01T12:00:00Z"
}
```

## 3. 用户管理API

### 3.1 用户注册
```
POST /api/v1/users/register
```

**请求参数：**
```json
{
  "username": "string",
  "password": "string",
  "realName": "string",
  "phone": "string",
  "studentId": "string",
  "role": "CUSTOMER|COURIER"
}
```

**响应示例：**
```json
{
  "code": 201,
  "message": "注册成功",
  "data": {
    "userId": 1,
    "username": "zhangsan",
    "realName": "张三",
    "phone": "13800138000",
    "studentId": "2021001",
    "role": "CUSTOMER",
    "balance": 0.00,
    "status": "ACTIVE",
    "createdAt": "2024-01-01T12:00:00Z"
  }
}
```

### 3.2 用户登录
```
POST /api/v1/users/login
```

**请求参数：**
```json
{
  "username": "string",
  "password": "string"
}
```

**响应示例：**
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "user": {
      "userId": 1,
      "username": "zhangsan",
      "realName": "张三",
      "role": "CUSTOMER"
    }
  }
}
```

### 3.3 获取用户信息
```
GET /api/v1/users/{userId}
```

**响应示例：**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "userId": 1,
    "username": "zhangsan",
    "realName": "张三",
    "phone": "13800138000",
    "studentId": "2021001",
    "role": "CUSTOMER",
    "avatarUrl": "http://example.com/avatar.jpg",
    "balance": 100.00,
    "status": "ACTIVE",
    "createdAt": "2024-01-01T12:00:00Z",
    "updatedAt": "2024-01-01T12:00:00Z"
  }
}
```

### 3.4 更新用户信息
```
PUT /api/v1/users/{userId}
```

**请求参数：**
```json
{
  "realName": "string",
  "phone": "string",
  "avatarUrl": "string"
}
```

### 3.5 修改密码
```
PUT /api/v1/users/{userId}/password
```

**请求参数：**
```json
{
  "oldPassword": "string",
  "newPassword": "string"
}
```

## 4. 地址管理API

### 4.1 获取用户地址列表
```
GET /api/v1/users/{userId}/addresses
```

**响应示例：**
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "addressId": 1,
      "userId": 1,
      "addressName": "宿舍",
      "campus": "主校区",
      "building": "1号楼",
      "room": "101",
      "isDefault": 1,
      "createdAt": "2024-01-01T12:00:00Z"
    }
  ]
}
```

### 4.2 添加地址
```
POST /api/v1/users/{userId}/addresses
```

**请求参数：**
```json
{
  "addressName": "string",
  "campus": "string",
  "building": "string",
  "room": "string",
  "isDefault": 0
}
```

### 4.3 更新地址
```
PUT /api/v1/addresses/{addressId}
```

### 4.4 删除地址
```
DELETE /api/v1/addresses/{addressId}
```

### 4.5 设置默认地址
```
PUT /api/v1/addresses/{addressId}/default
```

## 5. 订单管理API

### 5.1 创建订单
```
POST /api/v1/orders
```

**请求参数：**
```json
{
  "customerId": 1,
  "typeId": 1,
  "pickupLocation": "string",
  "pickupCode": "string",
  "deliveryAddressId": 1,
  "description": "string",
  "reward": 5.00
}
```

**响应示例：**
```json
{
  "code": 201,
  "message": "订单创建成功",
  "data": {
    "orderId": 1,
    "customerId": 1,
    "typeId": 1,
    "pickupLocation": "菜鸟驿站",
    "pickupCode": "1234",
    "deliveryAddressId": 1,
    "description": "普通快递",
    "reward": 5.00,
    "status": "PENDING",
    "createdAt": "2024-01-01T12:00:00Z"
  }
}
```

### 5.2 获取订单详情
```
GET /api/v1/orders/{orderId}
```

**响应示例：**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "orderId": 1,
    "customer": {
      "userId": 1,
      "username": "zhangsan",
      "realName": "张三",
      "phone": "13800138000"
    },
    "itemType": {
      "typeId": 1,
      "typeName": "普通快递",
      "description": "一般快递包裹"
    },
    "pickupLocation": "菜鸟驿站",
    "pickupCode": "1234",
    "deliveryAddress": {
      "addressId": 1,
      "addressName": "宿舍",
      "campus": "主校区",
      "building": "1号楼",
      "room": "101"
    },
    "description": "普通快递",
    "reward": 5.00,
    "status": "PENDING",
    "courier": null,
    "createdAt": "2024-01-01T12:00:00Z",
    "updatedAt": "2024-01-01T12:00:00Z",
    "completedAt": null
  }
}
```

### 5.3 获取订单列表
```
GET /api/v1/orders?page=1&size=10&status=PENDING&customerId=1
```

**查询参数：**
- page: 页码（默认1）
- size: 每页数量（默认10）
- status: 订单状态
- customerId: 客户ID
- courierId: 代取员ID

### 5.4 更新订单状态
```
PUT /api/v1/orders/{orderId}/status
```

**请求参数：**
```json
{
  "status": "ACCEPTED|IN_DELIVERY|COMPLETED|CANCELLED"
}
```

### 5.5 取消订单
```
DELETE /api/v1/orders/{orderId}
```

## 6. 接单管理API

### 6.1 代取员接单
```
POST /api/v1/orders/{orderId}/accept
```

**请求参数：**
```json
{
  "courierId": 1
}
```

**响应示例：**
```json
{
  "code": 201,
  "message": "接单成功",
  "data": {
    "acceptanceId": 1,
    "orderId": 1,
    "courierId": 1,
    "acceptedAt": "2024-01-01T12:00:00Z"
  }
}
```

### 6.2 获取可接订单列表
```
GET /api/v1/orders/available?page=1&size=10
```

### 6.3 获取代取员已接订单
```
GET /api/v1/couriers/{courierId}/orders?page=1&size=10&status=ACCEPTED
```

### 6.4 取消接单
```
DELETE /api/v1/acceptances/{acceptanceId}
```

## 7. 支付管理API

### 7.1 创建支付订单
```
POST /api/v1/payments
```

**请求参数：**
```json
{
  "orderId": 1,
  "amount": 5.00,
  "paymentMethod": "BALANCE|WECHAT|ALIPAY"
}
```

### 7.2 查询支付状态
```
GET /api/v1/payments/{paymentId}
```

### 7.3 获取用户余额
```
GET /api/v1/users/{userId}/balance
```

### 7.4 充值
```
POST /api/v1/users/{userId}/recharge
```

**请求参数：**
```json
{
  "amount": 100.00,
  "paymentMethod": "WECHAT|ALIPAY"
}
```

### 7.5 提现
```
POST /api/v1/users/{userId}/withdraw
```

**请求参数：**
```json
{
  "amount": 50.00,
  "bankAccount": "string"
}
```

### 7.6 交易记录
```
GET /api/v1/users/{userId}/transactions?page=1&size=10&type=RECHARGE|WITHDRAW|PAYMENT
```

## 8. 评价管理API

### 8.1 创建评价
```
POST /api/v1/ratings
```

**请求参数：**
```json
{
  "orderId": 1,
  "courierId": 1,
  "customerId": 1,
  "score": 5,
  "comment": "服务很好"
}
```

### 8.2 获取评价列表
```
GET /api/v1/ratings?courierId=1&page=1&size=10
```

### 8.3 获取代取员评价统计
```
GET /api/v1/couriers/{courierId}/rating-stats
```

**响应示例：**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "averageScore": 4.8,
    "totalRatings": 100,
    "scoreDistribution": {
      "5": 80,
      "4": 15,
      "3": 3,
      "2": 1,
      "1": 1
    }
  }
}
```

## 9. 通知管理API

### 9.1 发送通知
```
POST /api/v1/notifications
```

**请求参数：**
```json
{
  "userId": 1,
  "orderId": 1,
  "event": "ORDER_ACCEPTED",
  "title": "订单已被接单",
  "content": "您的订单已被代取员接单",
  "channel": "SYSTEM|SMS|EMAIL"
}
```

### 9.2 获取用户通知列表
```
GET /api/v1/users/{userId}/notifications?page=1&size=10&read=false
```

### 9.3 标记通知已读
```
PUT /api/v1/notifications/{notificationId}/read
```

### 9.4 批量标记已读
```
PUT /api/v1/users/{userId}/notifications/read-all
```

## 10. 快递类型管理API

### 10.1 获取快递类型列表
```
GET /api/v1/item-types
```

**响应示例：**
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "typeId": 1,
      "typeName": "普通快递",
      "description": "一般快递包裹",
      "createdAt": "2024-01-01T12:00:00Z"
    },
    {
      "typeId": 2,
      "typeName": "生鲜快递",
      "description": "需要冷藏的生鲜商品",
      "createdAt": "2024-01-01T12:00:00Z"
    }
  ]
}
```

### 10.2 创建快递类型
```
POST /api/v1/item-types
```

**请求参数：**
```json
{
  "typeName": "string",
  "description": "string"
}
```

## 11. 统计分析API

### 11.1 用户统计
```
GET /api/v1/stats/users
```

### 11.2 订单统计
```
GET /api/v1/stats/orders?startDate=2024-01-01&endDate=2024-01-31
```

### 11.3 收入统计
```
GET /api/v1/stats/revenue?userId=1&startDate=2024-01-01&endDate=2024-01-31
```

## 12. 错误码定义

| 错误码 | 错误信息 | 说明 |
|--------|----------|------|
| 1001 | 用户名已存在 | 注册时用户名重复 |
| 1002 | 用户名或密码错误 | 登录失败 |
| 1003 | 用户不存在 | 用户ID无效 |
| 1004 | 学号已被注册 | 学号重复 |
| 2001 | 订单不存在 | 订单ID无效 |
| 2002 | 订单状态错误 | 订单状态不允许当前操作 |
| 2003 | 订单已被接单 | 重复接单 |
| 2004 | 余额不足 | 账户余额不够支付 |
| 3001 | 地址不存在 | 地址ID无效 |
| 3002 | 默认地址不能删除 | 删除默认地址前需设置其他默认地址 |
| 4001 | 支付失败 | 支付过程中出现错误 |
| 4002 | 重复支付 | 订单已支付 |
| 5001 | 评价已存在 | 重复评价 |
| 5002 | 评价权限错误 | 只能评价自己的订单 |

## 13. 认证与授权

### 13.1 JWT Token
- 使用JWT进行用户认证
- Token有效期：24小时
- 刷新机制：Token过期前30分钟可刷新

### 13.2 请求头格式
```
Authorization: Bearer <token>
```

### 13.3 权限控制
- 用户只能操作自己的数据
- 代取员可以查看可接订单
- 管理员可以查看所有数据

## 14. 接口限流

### 14.1 限流规则
- 登录接口：每分钟最多5次
- 注册接口：每分钟最多3次
- 其他接口：每分钟最多100次

### 14.2 限流响应
```json
{
  "code": 429,
  "message": "请求过于频繁，请稍后再试",
  "timestamp": "2024-01-01T12:00:00Z"
}
```

## 15. 版本控制

### 15.1 版本策略
- 使用URL路径版本控制：`/api/v1/`
- 向后兼容原则
- 废弃接口提前通知

### 15.2 版本升级
- 新版本发布时保持旧版本可用
- 提供迁移指南
- 设置废弃时间表