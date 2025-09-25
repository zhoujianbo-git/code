package com.atguigu.rocketmq.consumer;

import com.atguigu.rocketmq.dto.SeckillRequestDTO;
import com.atguigu.rocketmq.service.SeckillService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.rocketmq.client.consumer.DefaultMQPushConsumer;
import org.apache.rocketmq.client.consumer.listener.ConsumeConcurrentlyContext;
import org.apache.rocketmq.client.consumer.listener.ConsumeConcurrentlyStatus;
import org.apache.rocketmq.client.consumer.listener.MessageListenerConcurrently;
import org.apache.rocketmq.client.exception.MQClientException;
import org.apache.rocketmq.common.message.MessageExt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.util.List;

@Component
public class SeckillMessageConsumer {
    private static final Logger log = LoggerFactory.getLogger(SeckillMessageConsumer.class);
    
    @Autowired
    private SeckillService seckillService;
    
    private DefaultMQPushConsumer consumer;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostConstruct
    public void init() throws MQClientException {
        // 实例化消费者
        consumer = new DefaultMQPushConsumer("seckill_consumer_group");
        
        // 设置NameServer的地址
        consumer.setNamesrvAddr("localhost:9876");
        
        // 订阅秒杀主题
        consumer.subscribe("seckill_topic", "*");
        
        // 设置消费线程数
        consumer.setConsumeThreadMin(10);
        consumer.setConsumeThreadMax(20);
        
        // 注册消息监听器
        consumer.registerMessageListener(new MessageListenerConcurrently() {
            @Override
            public ConsumeConcurrentlyStatus consumeMessage(
                    List<MessageExt> msgs,
                    ConsumeConcurrentlyContext context) {
                
                for (MessageExt msg : msgs) {
                    try {
                        String messageBody = new String(msg.getBody());
                        log.info("收到秒杀消息: {}", messageBody);
                        
                        // 解析秒杀请求
                        SeckillRequestDTO request = objectMapper.readValue(messageBody, SeckillRequestDTO.class);
                        
                        // 处理秒杀订单
                        seckillService.processSeckillOrder(request);
                        
                        log.info("秒杀消息处理完成: userId={}, seckillId={}, msgId={}", 
                            request.getUserId(), request.getSeckillId(), msg.getMsgId());
                        
                    } catch (Exception e) {
                        log.error("处理秒杀消息失败: msgId={}", msg.getMsgId(), e);
                        // 返回稍后重试
                        return ConsumeConcurrentlyStatus.RECONSUME_LATER;
                    }
                }
                
                return ConsumeConcurrentlyStatus.CONSUME_SUCCESS;
            }
        });
        
        // 启动消费者
        consumer.start();
        log.info("秒杀消息消费者启动成功");
    }

    @PreDestroy
    public void destroy() {
        if (consumer != null) {
            consumer.shutdown();
            log.info("秒杀消息消费者已关闭");
        }
    }
}