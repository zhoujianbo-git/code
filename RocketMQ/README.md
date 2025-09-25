# RocketMQ 消息发送示例

这个项目演示了如何在Spring Boot应用中使用Apache RocketMQ发送和接收消息。

## 项目结构

- `ProducerNormalMessageExample.java` - 独立的消息生产者示例
- `ConsumerNormalMessageExample.java` - 独立的消息消费者示例  
- `RocketMQProducerService.java` - Spring Boot服务类，用于发送消息
- `RocketMQController.java` - REST控制器，提供HTTP接口发送消息

## 前置条件

1. 确保RocketMQ服务已启动
   - NameServer默认端口：9876
   - Broker默认端口：10911

2. 创建Topic（可选，RocketMQ会自动创建）
   ```bash
   sh mqadmin updateTopic -n localhost:9876 -t yourNormalTopic -c DefaultCluster
   ```

## 使用方法

### 1. 运行独立的生产者示例
```bash
java -cp target/classes com.atguigu.rocketmq.pro.ProducerNormalMessageExample
```

### 2. 运行独立的消费者示例
```bash
java -cp target/classes com.atguigu.rocketmq.consumer.ConsumerNormalMessageExample
```

### 3. 启动Spring Boot应用
```bash
mvn spring-boot:run
```

### 4. 通过HTTP接口发送消息

#### 发送普通消息
```bash
curl -X POST "http://localhost:8080/api/rocketmq/send" \
  -d "topic=yourNormalTopic&tag=TestTag&message=Hello RocketMQ"
```

#### 发送带key的消息
```bash
curl -X POST "http://localhost:8080/api/rocketmq/send-with-key" \
  -d "topic=yourNormalTopic&tag=TestTag&key=messageKey123&message=Hello RocketMQ with Key"
```

#### 发送延时消息
```bash
curl -X POST "http://localhost:8080/api/rocketmq/send-delay" \
  -d "topic=yourNormalTopic&tag=TestTag&message=Delayed Message&delayLevel=3"
```

## 延时消息等级说明

RocketMQ支持18个延时等级：
- 1：1s
- 2：5s  
- 3：10s
- 4：30s
- 5：1m
- 6：2m
- 7：3m
- 8：4m
- 9：5m
- 10：6m
- 11：7m
- 12：8m
- 13：9m
- 14：10m
- 15：20m
- 16：30m
- 17：1h
- 18：2h

## 配置说明

在`application.properties`中可以修改以下配置：

```properties
# RocketMQ NameServer地址
rocketmq.nameserver.address=localhost:9876

# 生产者组名
rocketmq.producer.group=default_producer_group

# 应用端口
server.port=8080
```

## 注意事项

1. 确保RocketMQ服务正常运行
2. 生产者组名在同一个集群中应该唯一
3. Topic会自动创建，但建议提前创建并设置合适的队列数量
4. 消费者需要单独启动才能接收消息