# API测试用例文档

## 1. 测试环境配置

### 1.1 测试环境信息
- **测试环境**: http://localhost:8080
- **API版本**: v1
- **认证方式**: JWT Token
- **Content-Type**: application/json

### 1.2 测试数据准备

#### 1.2.1 测试用户数据
```json
{
  "testUsers": [
    {
      "username": "customer001",
      "password": "123456",
      "realName": "张三",
      "phone": "13800138001",
      "studentId": "20210001",
      "role": "CUSTOMER"
    },
    {
      "username": "courier001", 
      "password": "123456",
      "realName": "李四",
      "phone": "13800138002",
      "studentId": "20210002",
      "role": "COURIER"
    }
  ]
}
```

#### 1.2.2 测试地址数据
```json
{
  "testAddresses": [
    {
      "recipientName": "张三",
      "phone": "13800138001",
      "address": "北京市海淀区清华大学紫荆公寓1号楼101",
      "isDefault": true
    }
  ]
}
```

## 2. 用户管理API测试用例

### 2.1 用户注册 POST /api/v1/users/register

#### 测试用例 2.1.1: 正常注册
```http
POST /api/v1/users/register
Content-Type: application/json

{
  "username": "testuser001",
  "password": "123456",
  "realName": "测试用户",
  "phone": "13800138888",
  "studentId": "20240001",
  "role": "CUSTOMER"
}
```

**期望结果:**
```json
{
  "code": 201,
  "message": "注册成功",
  "data": {
    "userId": 1,
    "username": "testuser001",
    "realName": "测试用户",
    "phone": "13800138888",
    "studentId": "20240001",
    "role": "CUSTOMER",
    "balance": 0.00,
    "createdAt": "2024-01-01T12:00:00"
  },
  "timestamp": "2024-01-01T12:00:00"
}
```

#### 测试用例 2.1.2: 用户名已存在
```http
POST /api/v1/users/register
Content-Type: application/json

{
  "username": "testuser001",
  "password": "123456",
  "realName": "重复用户",
  "phone": "13800138999",
  "studentId": "20240002",
  "role": "CUSTOMER"
}
```

**期望结果:**
```json
{
  "code": 2002,
  "message": "用户名已存在",
  "data": null,
  "timestamp": "2024-01-01T12:00:00"
}
```

#### 测试用例 2.1.3: 参数验证失败
```http
POST /api/v1/users/register
Content-Type: application/json

{
  "username": "",
  "password": "123",
  "realName": "",
  "phone": "138001388",
  "studentId": "",
  "role": "INVALID"
}
```

**期望结果:**
```json
{
  "code": 1002,
  "message": "参数验证失败",
  "data": {
    "errors": {
      "username": "用户名不能为空",
      "password": "密码长度必须在6-20个字符之间",
      "realName": "真实姓名不能为空",
      "phone": "手机号格式不正确",
      "studentId": "学号不能为空",
      "role": "用户角色无效"
    }
  },
  "timestamp": "2024-01-01T12:00:00"
}
```

### 2.2 用户登录 POST /api/v1/users/login

#### 测试用例 2.2.1: 正常登录
```http
POST /api/v1/users/login
Content-Type: application/json

{
  "username": "testuser001",
  "password": "123456"
}
```

**期望结果:**
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "user": {
      "userId": 1,
      "username": "testuser001",
      "realName": "测试用户",
      "role": "CUSTOMER"
    }
  },
  "timestamp": "2024-01-01T12:00:00"
}
```

#### 测试用例 2.2.2: 用户名或密码错误
```http
POST /api/v1/users/login
Content-Type: application/json

{
  "username": "testuser001",
  "password": "wrongpassword"
}
```

**期望结果:**
```json
{
  "code": 2004,
  "message": "用户名或密码错误",
  "data": null,
  "timestamp": "2024-01-01T12:00:00"
}
```

### 2.3 获取用户信息 GET /api/v1/users/{userId}

#### 测试用例 2.3.1: 正常获取用户信息
```http
GET /api/v1/users/1
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**期望结果:**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "userId": 1,
    "username": "testuser001",
    "realName": "测试用户",
    "phone": "13800138888",
    "studentId": "20240001",
    "role": "CUSTOMER",
    "balance": 100.00,
    "createdAt": "2024-01-01T12:00:00"
  },
  "timestamp": "2024-01-01T12:00:00"
}
```

#### 测试用例 2.3.2: 用户不存在
```http
GET /api/v1/users/999
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**期望结果:**
```json
{
  "code": 2001,
  "message": "用户不存在",
  "data": null,
  "timestamp": "2024-01-01T12:00:00"
}
```

## 3. 地址管理API测试用例

### 3.1 创建地址 POST /api/v1/addresses

#### 测试用例 3.1.1: 正常创建地址
```http
POST /api/v1/addresses
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
  "recipientName": "张三",
  "phone": "13800138001",
  "address": "北京市海淀区清华大学紫荆公寓1号楼101",
  "isDefault": true
}
```

**期望结果:**
```json
{
  "code": 201,
  "message": "地址创建成功",
  "data": {
    "addressId": 1,
    "userId": 1,
    "recipientName": "张三",
    "phone": "13800138001",
    "address": "北京市海淀区清华大学紫荆公寓1号楼101",
    "isDefault": true,
    "createdAt": "2024-01-01T12:00:00"
  },
  "timestamp": "2024-01-01T12:00:00"
}
```

### 3.2 获取用户地址列表 GET /api/v1/addresses

#### 测试用例 3.2.1: 正常获取地址列表
```http
GET /api/v1/addresses
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**期望结果:**
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "addressId": 1,
      "userId": 1,
      "recipientName": "张三",
      "phone": "13800138001",
      "address": "北京市海淀区清华大学紫荆公寓1号楼101",
      "isDefault": true,
      "createdAt": "2024-01-01T12:00:00"
    }
  ],
  "timestamp": "2024-01-01T12:00:00"
}
```

## 4. 订单管理API测试用例

### 4.1 创建订单 POST /api/v1/orders

#### 测试用例 4.1.1: 正常创建订单
```http
POST /api/v1/orders
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
  "description": "帮忙取快递，菜鸟驿站",
  "pickupLocation": "菜鸟驿站(清华大学店)",
  "deliveryAddressId": 1,
  "itemTypeId": 1,
  "reward": 5.00,
  "notes": "快递比较重，需要男生帮忙"
}
```

**期望结果:**
```json
{
  "code": 201,
  "message": "订单创建成功",
  "data": {
    "orderId": 1,
    "customerId": 1,
    "description": "帮忙取快递，菜鸟驿站",
    "pickupLocation": "菜鸟驿站(清华大学店)",
    "deliveryAddress": {
      "addressId": 1,
      "recipientName": "张三",
      "phone": "13800138001",
      "address": "北京市海淀区清华大学紫荆公寓1号楼101"
    },
    "itemType": {
      "typeId": 1,
      "typeName": "快递包裹"
    },
    "reward": 5.00,
    "status": "PENDING",
    "notes": "快递比较重，需要男生帮忙",
    "createdAt": "2024-01-01T12:00:00"
  },
  "timestamp": "2024-01-01T12:00:00"
}
```

#### 测试用例 4.1.2: 余额不足
```http
POST /api/v1/orders
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
  "description": "帮忙取快递",
  "pickupLocation": "菜鸟驿站",
  "deliveryAddressId": 1,
  "itemTypeId": 1,
  "reward": 1000.00,
  "notes": ""
}
```

**期望结果:**
```json
{
  "code": 2006,
  "message": "余额不足",
  "data": null,
  "timestamp": "2024-01-01T12:00:00"
}
```

### 4.2 获取订单列表 GET /api/v1/orders

#### 测试用例 4.2.1: 正常获取订单列表（分页）
```http
GET /api/v1/orders?page=1&size=10&status=PENDING
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**期望结果:**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "list": [
      {
        "orderId": 1,
        "customerId": 1,
        "customerName": "张三",
        "description": "帮忙取快递，菜鸟驿站",
        "pickupLocation": "菜鸟驿站(清华大学店)",
        "reward": 5.00,
        "status": "PENDING",
        "createdAt": "2024-01-01T12:00:00"
      }
    ],
    "pagination": {
      "page": 1,
      "size": 10,
      "total": 1,
      "pages": 1
    }
  },
  "timestamp": "2024-01-01T12:00:00"
}
```

### 4.3 获取订单详情 GET /api/v1/orders/{orderId}

#### 测试用例 4.3.1: 正常获取订单详情
```http
GET /api/v1/orders/1
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**期望结果:**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "orderId": 1,
    "customerId": 1,
    "customerName": "张三",
    "customerPhone": "13800138001",
    "description": "帮忙取快递，菜鸟驿站",
    "pickupLocation": "菜鸟驿站(清华大学店)",
    "deliveryAddress": {
      "addressId": 1,
      "recipientName": "张三",
      "phone": "13800138001",
      "address": "北京市海淀区清华大学紫荆公寓1号楼101"
    },
    "itemType": {
      "typeId": 1,
      "typeName": "快递包裹"
    },
    "reward": 5.00,
    "status": "PENDING",
    "notes": "快递比较重，需要男生帮忙",
    "createdAt": "2024-01-01T12:00:00",
    "updatedAt": "2024-01-01T12:00:00"
  },
  "timestamp": "2024-01-01T12:00:00"
}
```

## 5. 接单管理API测试用例

### 5.1 接单 POST /api/v1/acceptances

#### 测试用例 5.1.1: 正常接单
```http
POST /api/v1/acceptances
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
  "orderId": 1
}
```

**期望结果:**
```json
{
  "code": 201,
  "message": "接单成功",
  "data": {
    "acceptanceId": 1,
    "orderId": 1,
    "courierId": 2,
    "courierName": "李四",
    "courierPhone": "13800138002",
    "status": "ACCEPTED",
    "acceptedAt": "2024-01-01T12:00:00"
  },
  "timestamp": "2024-01-01T12:00:00"
}
```

#### 测试用例 5.1.2: 订单已被接单
```http
POST /api/v1/acceptances
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
  "orderId": 1
}
```

**期望结果:**
```json
{
  "code": 3003,
  "message": "订单已被接单",
  "data": null,
  "timestamp": "2024-01-01T12:00:00"
}
```

### 5.2 获取可接订单列表 GET /api/v1/acceptances/available

#### 测试用例 5.2.1: 正常获取可接订单
```http
GET /api/v1/acceptances/available?page=1&size=10
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**期望结果:**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "list": [
      {
        "orderId": 2,
        "customerId": 1,
        "customerName": "张三",
        "description": "帮忙取外卖",
        "pickupLocation": "学校食堂",
        "reward": 3.00,
        "status": "PENDING",
        "createdAt": "2024-01-01T13:00:00"
      }
    ],
    "pagination": {
      "page": 1,
      "size": 10,
      "total": 1,
      "pages": 1
    }
  },
  "timestamp": "2024-01-01T12:00:00"
}
```

## 6. 支付管理API测试用例

### 6.1 创建支付 POST /api/v1/payments

#### 测试用例 6.1.1: 正常创建支付
```http
POST /api/v1/payments
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
  "orderId": 1,
  "amount": 5.00,
  "paymentMethod": "BALANCE"
}
```

**期望结果:**
```json
{
  "code": 201,
  "message": "支付成功",
  "data": {
    "paymentId": 1,
    "orderId": 1,
    "userId": 1,
    "amount": 5.00,
    "paymentMethod": "BALANCE",
    "status": "SUCCESS",
    "paidAt": "2024-01-01T12:00:00"
  },
  "timestamp": "2024-01-01T12:00:00"
}
```

### 6.2 账户充值 POST /api/v1/payments/recharge

#### 测试用例 6.2.1: 正常充值
```http
POST /api/v1/payments/recharge
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
  "amount": 100.00,
  "paymentMethod": "ALIPAY"
}
```

**期望结果:**
```json
{
  "code": 200,
  "message": "充值成功",
  "data": {
    "transactionId": "TXN20240101120001",
    "amount": 100.00,
    "balance": 200.00,
    "paymentMethod": "ALIPAY",
    "status": "SUCCESS",
    "createdAt": "2024-01-01T12:00:00"
  },
  "timestamp": "2024-01-01T12:00:00"
}
```

### 6.3 提现 POST /api/v1/payments/withdraw

#### 测试用例 6.3.1: 正常提现
```http
POST /api/v1/payments/withdraw
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
  "amount": 50.00,
  "withdrawMethod": "ALIPAY",
  "account": "13800138002"
}
```

**期望结果:**
```json
{
  "code": 200,
  "message": "提现申请已提交",
  "data": {
    "withdrawId": 1,
    "amount": 50.00,
    "withdrawMethod": "ALIPAY",
    "account": "13800138002",
    "status": "PENDING",
    "appliedAt": "2024-01-01T12:00:00"
  },
  "timestamp": "2024-01-01T12:00:00"
}
```

## 7. 评价管理API测试用例

### 7.1 创建评价 POST /api/v1/ratings

#### 测试用例 7.1.1: 正常创建评价
```http
POST /api/v1/ratings
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
  "orderId": 1,
  "courierId": 2,
  "rating": 5,
  "comment": "服务很好，送达及时"
}
```

**期望结果:**
```json
{
  "code": 201,
  "message": "评价成功",
  "data": {
    "ratingId": 1,
    "orderId": 1,
    "customerId": 1,
    "courierId": 2,
    "rating": 5,
    "comment": "服务很好，送达及时",
    "createdAt": "2024-01-01T12:00:00"
  },
  "timestamp": "2024-01-01T12:00:00"
}
```

### 7.2 获取配送员评价列表 GET /api/v1/ratings/courier/{courierId}

#### 测试用例 7.2.1: 正常获取配送员评价
```http
GET /api/v1/ratings/courier/2?page=1&size=10
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**期望结果:**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "list": [
      {
        "ratingId": 1,
        "orderId": 1,
        "customerName": "张三",
        "rating": 5,
        "comment": "服务很好，送达及时",
        "createdAt": "2024-01-01T12:00:00"
      }
    ],
    "pagination": {
      "page": 1,
      "size": 10,
      "total": 1,
      "pages": 1
    }
  },
  "timestamp": "2024-01-01T12:00:00"
}
```

## 8. 通知管理API测试用例

### 8.1 发送通知 POST /api/v1/notifications

#### 测试用例 8.1.1: 正常发送通知
```http
POST /api/v1/notifications
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
  "userId": 1,
  "orderId": 1,
  "event": "ORDER_ACCEPTED",
  "title": "订单已被接单",
  "content": "您的订单已被配送员李四接单，请保持手机畅通",
  "channel": "APP"
}
```

**期望结果:**
```json
{
  "code": 201,
  "message": "通知发送成功",
  "data": {
    "notificationId": 1,
    "userId": 1,
    "orderId": 1,
    "event": "ORDER_ACCEPTED",
    "title": "订单已被接单",
    "content": "您的订单已被配送员李四接单，请保持手机畅通",
    "channel": "APP",
    "sentAt": "2024-01-01T12:00:00"
  },
  "timestamp": "2024-01-01T12:00:00"
}
```

### 8.2 获取用户通知列表 GET /api/v1/notifications

#### 测试用例 8.2.1: 正常获取通知列表
```http
GET /api/v1/notifications?page=1&size=10&unreadOnly=false
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**期望结果:**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "list": [
      {
        "notificationId": 1,
        "orderId": 1,
        "event": "ORDER_ACCEPTED",
        "title": "订单已被接单",
        "content": "您的订单已被配送员李四接单，请保持手机畅通",
        "channel": "APP",
        "sentAt": "2024-01-01T12:00:00",
        "readAt": null
      }
    ],
    "pagination": {
      "page": 1,
      "size": 10,
      "total": 1,
      "pages": 1
    }
  },
  "timestamp": "2024-01-01T12:00:00"
}
```

## 9. 统计分析API测试用例

### 9.1 用户统计 GET /api/v1/statistics/users

#### 测试用例 9.1.1: 正常获取用户统计
```http
GET /api/v1/statistics/users?startDate=2024-01-01&endDate=2024-01-31
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**期望结果:**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "totalUsers": 100,
    "newUsers": 20,
    "activeUsers": 80,
    "customerCount": 70,
    "courierCount": 30
  },
  "timestamp": "2024-01-01T12:00:00"
}
```

### 9.2 订单统计 GET /api/v1/statistics/orders

#### 测试用例 9.2.1: 正常获取订单统计
```http
GET /api/v1/statistics/orders?startDate=2024-01-01&endDate=2024-01-31
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**期望结果:**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "totalOrders": 500,
    "completedOrders": 450,
    "pendingOrders": 30,
    "cancelledOrders": 20,
    "completionRate": 90.0,
    "averageReward": 4.5
  },
  "timestamp": "2024-01-01T12:00:00"
}
```

## 10. 性能测试用例

### 10.1 并发测试场景

#### 10.1.1 用户注册并发测试
- **测试目标**: 验证系统在高并发用户注册时的稳定性
- **并发用户数**: 100
- **测试时长**: 60秒
- **期望结果**: 
  - 响应时间 < 2秒
  - 成功率 > 95%
  - 无数据重复或丢失

#### 10.1.2 订单创建并发测试
- **测试目标**: 验证订单创建的并发处理能力
- **并发用户数**: 50
- **测试时长**: 30秒
- **期望结果**:
  - 响应时间 < 1秒
  - 成功率 > 98%
  - 余额扣减准确

#### 10.1.3 接单并发测试
- **测试目标**: 验证多个配送员同时接单的处理
- **并发用户数**: 20
- **测试场景**: 同时抢单
- **期望结果**:
  - 只有一个配送员成功接单
  - 其他配送员收到"订单已被接单"提示
  - 无数据不一致

### 10.2 压力测试场景

#### 10.2.1 API接口压力测试
```bash
# 使用Apache Bench进行压力测试
ab -n 1000 -c 10 -H "Authorization: Bearer TOKEN" \
   -H "Content-Type: application/json" \
   -p order_data.json \
   http://localhost:8080/api/v1/orders
```

**期望结果:**
- QPS > 100
- 平均响应时间 < 500ms
- 99%请求响应时间 < 1000ms

## 11. 安全测试用例

### 11.1 认证测试

#### 测试用例 11.1.1: 无Token访问
```http
GET /api/v1/users/1
```

**期望结果:**
```json
{
  "code": 7001,
  "message": "未授权访问",
  "data": null,
  "timestamp": "2024-01-01T12:00:00"
}
```

#### 测试用例 11.1.2: 无效Token访问
```http
GET /api/v1/users/1
Authorization: Bearer invalid_token
```

**期望结果:**
```json
{
  "code": 7003,
  "message": "Token无效",
  "data": null,
  "timestamp": "2024-01-01T12:00:00"
}
```

### 11.2 权限测试

#### 测试用例 11.2.1: 越权访问其他用户信息
```http
GET /api/v1/users/2
Authorization: Bearer user1_token
```

**期望结果:**
```json
{
  "code": 7004,
  "message": "权限不足",
  "data": null,
  "timestamp": "2024-01-01T12:00:00"
}
```

### 11.3 SQL注入测试

#### 测试用例 11.3.1: 用户名SQL注入
```http
POST /api/v1/users/login
Content-Type: application/json

{
  "username": "admin' OR '1'='1",
  "password": "password"
}
```

**期望结果:**
```json
{
  "code": 2004,
  "message": "用户名或密码错误",
  "data": null,
  "timestamp": "2024-01-01T12:00:00"
}
```

## 12. 自动化测试脚本

### 12.1 Postman测试集合

#### 12.1.1 环境变量配置
```json
{
  "name": "Express Delivery API Test",
  "values": [
    {
      "key": "baseUrl",
      "value": "http://localhost:8080/api/v1",
      "enabled": true
    },
    {
      "key": "token",
      "value": "",
      "enabled": true
    }
  ]
}
```

#### 12.1.2 预请求脚本（登录获取Token）
```javascript
// 登录获取Token
pm.sendRequest({
    url: pm.environment.get("baseUrl") + "/users/login",
    method: 'POST',
    header: {
        'Content-Type': 'application/json'
    },
    body: {
        mode: 'raw',
        raw: JSON.stringify({
            username: "testuser001",
            password: "123456"
        })
    }
}, function (err, response) {
    if (response.code === 200) {
        const responseJson = response.json();
        pm.environment.set("token", responseJson.data.token);
    }
});
```

#### 12.1.3 测试脚本示例
```javascript
// 验证响应状态码
pm.test("Status code is 200", function () {
    pm.response.to.have.status(200);
});

// 验证响应格式
pm.test("Response has correct format", function () {
    const responseJson = pm.response.json();
    pm.expect(responseJson).to.have.property('code');
    pm.expect(responseJson).to.have.property('message');
    pm.expect(responseJson).to.have.property('data');
    pm.expect(responseJson).to.have.property('timestamp');
});

// 验证业务逻辑
pm.test("User created successfully", function () {
    const responseJson = pm.response.json();
    pm.expect(responseJson.code).to.eql(201);
    pm.expect(responseJson.message).to.eql("注册成功");
    pm.expect(responseJson.data).to.have.property('userId');
});

// 设置环境变量
pm.test("Set userId to environment", function () {
    const responseJson = pm.response.json();
    if (responseJson.data && responseJson.data.userId) {
        pm.environment.set("userId", responseJson.data.userId);
    }
});
```

### 12.2 JUnit测试类示例

```java
package com.itzhou.express_delivery.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureWebMvc
class ApiIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private String token;
    
    @BeforeEach
    void setUp() throws Exception {
        // 登录获取Token
        String loginRequest = """
            {
                "username": "testuser001",
                "password": "123456"
            }
            """;
        
        MvcResult result = mockMvc.perform(post("/api/v1/users/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginRequest))
                .andExpect(status().isOk())
                .andReturn();
        
        // 提取Token
        String response = result.getResponse().getContentAsString();
        // 解析response获取token
        this.token = "Bearer " + extractTokenFromResponse(response);
    }
    
    @Test
    void testCreateOrder() throws Exception {
        String orderRequest = """
            {
                "description": "帮忙取快递",
                "pickupLocation": "菜鸟驿站",
                "deliveryAddressId": 1,
                "itemTypeId": 1,
                "reward": 5.00,
                "notes": "快递比较重"
            }
            """;
        
        mockMvc.perform(post("/api/v1/orders")
                .header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(orderRequest))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value(201))
                .andExpect(jsonPath("$.message").value("订单创建成功"))
                .andExpect(jsonPath("$.data.orderId").exists())
                .andExpect(jsonPath("$.data.status").value("PENDING"));
    }
    
    private String extractTokenFromResponse(String response) {
        // 实现Token提取逻辑
        return "";
    }
}
```

## 13. 测试报告模板

### 13.1 测试执行报告

```markdown
# API测试执行报告

## 测试概述
- **测试时间**: 2024-01-01 12:00:00 - 2024-01-01 18:00:00
- **测试环境**: http://localhost:8080
- **测试版本**: v1.0.0
- **测试人员**: 测试团队

## 测试结果统计
- **总测试用例数**: 85
- **通过用例数**: 82
- **失败用例数**: 3
- **通过率**: 96.47%

## 功能模块测试结果
| 模块 | 总用例 | 通过 | 失败 | 通过率 |
|------|--------|------|------|--------|
| 用户管理 | 15 | 15 | 0 | 100% |
| 地址管理 | 8 | 8 | 0 | 100% |
| 订单管理 | 20 | 19 | 1 | 95% |
| 接单管理 | 12 | 12 | 0 | 100% |
| 支付管理 | 15 | 13 | 2 | 86.67% |
| 评价管理 | 8 | 8 | 0 | 100% |
| 通知管理 | 7 | 7 | 0 | 100% |

## 失败用例分析
1. **订单管理-大额订单创建**: 余额验证逻辑存在精度问题
2. **支付管理-并发充值**: 高并发场景下余额更新不准确
3. **支付管理-提现限额**: 单日提现限额验证缺失

## 性能测试结果
- **平均响应时间**: 245ms
- **95%响应时间**: 580ms
- **最大并发数**: 100
- **错误率**: 0.5%

## 建议和改进
1. 修复余额计算精度问题
2. 优化并发场景下的数据一致性
3. 增加提现限额验证
4. 提升高并发场景下的性能表现
```

这个测试用例文档提供了完整的API测试覆盖，包括功能测试、性能测试、安全测试和自动化测试脚本，为项目的质量保证提供了全面的测试支持。