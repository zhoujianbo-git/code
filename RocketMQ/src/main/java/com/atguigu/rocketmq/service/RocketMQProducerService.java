package com.atguigu.rocketmq.service;

import org.apache.rocketmq.client.producer.DefaultMQProducer;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.common.message.Message;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.nio.charset.StandardCharsets;

@Service
public class RocketMQProducerService {
    private static final Logger log = LoggerFactory.getLogger(RocketMQProducerService.class);

    @Value("${rocketmq.nameserver.address:localhost:9876}")
    private String nameServerAddress;

    @Value("${rocketmq.producer.group:default_producer_group}")
    private String producerGroup;

    private DefaultMQProducer producer;

    @PostConstruct
    public void init() throws Exception {
        // 初始化生产者
        producer = new DefaultMQProducer(producerGroup);
        producer.setNamesrvAddr(nameServerAddress);
        producer.start();
        log.info("RocketMQ Producer started successfully with nameServer: {}", nameServerAddress);
    }

    @PreDestroy
    public void destroy() {
        if (producer != null) {
            producer.shutdown();
            log.info("RocketMQ Producer shutdown successfully");
        }
    }

    /**
     * 发送普通消息
     */
    public SendResult sendMessage(String topic, String tag, String message) throws Exception {
        return sendMessage(topic, tag, null, message);
    }

    /**
     * 发送带key的消息
     */
    public SendResult sendMessage(String topic, String tag, String key, String message) throws Exception {
        Message msg = new Message(topic, tag, key, message.getBytes(StandardCharsets.UTF_8));
        SendResult result = producer.send(msg);
        log.info("Send message successfully, topic: {}, tag: {}, key: {}, msgId: {}, status: {}", 
                topic, tag, key, result.getMsgId(), result.getSendStatus());
        return result;
    }

    /**
     * 发送延时消息
     */
    public SendResult sendDelayMessage(String topic, String tag, String message, int delayLevel) throws Exception {
        Message msg = new Message(topic, tag, message.getBytes(StandardCharsets.UTF_8));
        // 设置延时等级，1s 5s 10s 30s 1m 2m 3m 4m 5m 6m 7m 8m 9m 10m 20m 30m 1h 2h
        msg.setDelayTimeLevel(delayLevel);
        SendResult result = producer.send(msg);
        log.info("Send delay message successfully, topic: {}, tag: {}, delayLevel: {}, msgId: {}", 
                topic, tag, delayLevel, result.getMsgId());
        return result;
    }
}