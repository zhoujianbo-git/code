# Postman接口测试使用指南

本文档介绍如何使用Postman测试RocketMQ秒杀系统的所有API接口。

## 📁 文件说明

- `RocketMQ_Seckill_API_Tests.postman_collection.json` - 主要的接口测试集合
- `seckill-test-environment.postman_environment.json` - 测试环境配置

## 🚀 快速开始

### 1. 导入Postman集合
1. 打开Postman应用
2. 点击左上角 "Import" 按钮
3. 选择 `RocketMQ_Seckill_API_Tests.postman_collection.json` 文件
4. 导入成功后可以看到 "RocketMQ秒杀系统API测试" 集合

### 2. 导入环境配置
1. 在Postman中点击右上角的环境下拉菜单
2. 选择 "Import" 
3. 选择 `seckill-test-environment.postman_environment.json` 文件
4. 选择 "秒杀系统测试环境" 作为当前环境

### 3. 修改环境变量（可选）
- `baseUrl`: 服务器地址，默认 `http://localhost:8081`
- `seckillId`: 默认秒杀商品ID，可以是 1、2、3
- `userId`: 默认用户ID，测试时可以修改

## 📋 接口测试顺序

### 基础流程测试
```
1. 初始化秒杀库存 → 
2. 获取秒杀商品列表 → 
3. 秒杀购买接口 → 
4. 查询库存变化
```

### 详细测试步骤

#### Step 1: 初始化秒杀库存
- **接口**: `POST /api/seckill/init-stock`
- **说明**: 将秒杀商品库存加载到Redis中
- **预期结果**: `{"success": true, "message": "库存初始化成功"}`

#### Step 2: 获取秒杀商品列表
- **接口**: `GET /api/seckill/products`
- **说明**: 查看所有秒杀商品信息和当前库存
- **预期结果**: 返回3个商品的详细信息

#### Step 3: 秒杀购买测试
- **接口1**: `POST /api/seckill/buy` (JSON格式)
- **接口2**: `POST /api/seckill/quick-buy` (URL参数格式)
- **说明**: 模拟用户进行秒杀购买
- **预期结果**: `{"success": true, "message": "秒杀请求已提交，请稍后查看订单状态"}`

#### Step 4: 查询库存变化
- **接口**: `GET /api/seckill/stock/{seckillId}`
- **说明**: 查看秒杀后的库存变化
- **预期结果**: 库存数量应该减少

## 🔥 高并发测试

### 使用Postman Runner进行压力测试

1. **选择测试集合**
   - 右键点击 "高并发测试场景" 文件夹
   - 选择 "Run collection"

2. **配置压力测试参数**
   - **Iterations**: 100 (执行100次)
   - **Delay**: 0ms (无延迟)
   - **Data File**: 可以上传包含不同userId的CSV文件

3. **创建测试数据文件**
   创建 `test-users.csv` 文件：
   ```csv
   userId
   1001
   1002
   1003
   1004
   ...
   ```

### 监控测试结果
- 查看 **Test Results** 面板
- 关注 **Response Time** 分布
- 检查 **Pass Rate** 成功率
- 观察 **Error Messages** 错误信息

## 📊 测试场景说明

### 1. 秒杀系统接口组
| 接口名称 | 方法 | 用途 | 重要性 |
|---------|------|------|--------|
| 初始化秒杀库存 | POST | 系统初始化 | ⭐⭐⭐ |
| 获取秒杀商品列表 | GET | 商品展示 | ⭐⭐ |
| 秒杀购买接口(JSON) | POST | 核心业务 | ⭐⭐⭐ |
| 快速秒杀接口(表单) | POST | 核心业务 | ⭐⭐⭐ |
| 查询指定商品库存 | GET | 库存监控 | ⭐⭐ |

### 2. RocketMQ通用接口组
| 接口名称 | 方法 | 用途 | 重要性 |
|---------|------|------|--------|
| 发送普通消息 | POST | 消息测试 | ⭐⭐ |
| 发送带Key的消息 | POST | 消息追踪 | ⭐⭐ |
| 发送延时消息 | POST | 延时功能 | ⭐⭐ |

### 3. 高并发测试场景组
| 接口名称 | 商品 | 库存 | 限购 |
|---------|------|------|------|
| 智能手机秒杀 | seckillId=1 | 10台 | 1台/人 |
| 笔记本电脑秒杀 | seckillId=2 | 5台 | 1台/人 |
| 无线耳机秒杀 | seckillId=3 | 20个 | 2个/人 |

## 🧪 自动化测试脚本

### 内置测试断言
每个请求都包含以下自动化测试：

```javascript
// 基础检查
pm.test("Status code is 200", function () {
    pm.response.to.have.status(200);
});

pm.test("Response time is less than 2000ms", function () {
    pm.expect(pm.response.responseTime).to.be.below(2000);
});

// 秒杀接口专用检查
pm.test("Seckill response has required fields", function () {
    const jsonData = pm.response.json();
    pm.expect(jsonData).to.have.property('success');
    pm.expect(jsonData).to.have.property('message');
});
```

### 自定义变量
- `{{$randomInt}}`: 生成随机整数用户ID
- `{{$timestamp}}`: 当前时间戳
- `{{baseUrl}}`: 服务器基础地址
- `{{seckillId}}`: 秒杀商品ID

## 🎯 测试重点关注项

### 1. 性能指标
- **响应时间**: 秒杀接口应小于500ms
- **并发处理**: 支持100+并发请求
- **成功率**: 正常情况下应达到95%+

### 2. 业务逻辑
- **库存准确性**: 库存不能超卖
- **防重复购买**: 同一用户不能重复秒杀
- **限购控制**: 遵守每人限购数量

### 3. 异常处理
- **库存不足**: 返回相应错误信息
- **参数错误**: 参数校验正确
- **系统异常**: 优雅降级

## 🔧 故障排查

### 常见问题及解决方案

#### 1. 连接失败
- 检查Spring Boot应用是否启动 (端口8081)
- 确认RocketMQ和Redis服务是否运行
- 检查防火墙设置

#### 2. 库存异常
- 重新执行 "初始化秒杀库存" 接口
- 检查Redis连接是否正常
- 查看应用日志排查问题

#### 3. 消息发送失败
- 确认RocketMQ NameServer正在运行
- 检查Broker状态
- 查看Producer连接日志

### 日志查看
```bash
# 查看应用日志
tail -f logs/spring.log

# 查看秒杀相关日志
grep "秒杀" logs/spring.log

# 查看RocketMQ相关日志
grep "RocketMQ" logs/spring.log
```

## 📈 性能基准

### 预期性能指标
- **单接口QPS**: 1000+
- **平均响应时间**: 100-300ms
- **99%响应时间**: <1000ms
- **库存准确率**: 100%
- **消息投递成功率**: 99.9%+

### 压测建议
1. **预热阶段**: 先执行50次请求预热系统
2. **正式测试**: 模拟真实用户行为模式
3. **监控指标**: 同时监控系统资源使用情况
4. **结果分析**: 关注错误日志和性能瓶颈点