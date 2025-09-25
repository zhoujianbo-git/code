package com.atguigu.rocketmq.controller;

import com.atguigu.rocketmq.service.RocketMQProducerService;
import org.apache.rocketmq.client.producer.SendResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rocketmq")
public class RocketMQController {

    @Autowired
    private RocketMQProducerService producerService;

    /**
     * 发送普通消息
     */
    @PostMapping("/send")
    public String sendMessage(@RequestParam String topic,
                            @RequestParam String tag,
                            @RequestParam String message) {
        try {
            SendResult result = producerService.sendMessage(topic, tag, message);
            return "Message sent successfully! MsgId: " + result.getMsgId();
        } catch (Exception e) {
            return "Failed to send message: " + e.getMessage();
        }
    }

    /**
     * 发送带key的消息
     */
    @PostMapping("/send-with-key")
    public String sendMessageWithKey(@RequestParam String topic,
                                   @RequestParam String tag,
                                   @RequestParam String key,
                                   @RequestParam String message) {
        try {
            SendResult result = producerService.sendMessage(topic, tag, key, message);
            return "Message sent successfully! MsgId: " + result.getMsgId();
        } catch (Exception e) {
            return "Failed to send message: " + e.getMessage();
        }
    }

    /**
     * 发送延时消息
     */
    @PostMapping("/send-delay")
    public String sendDelayMessage(@RequestParam String topic,
                                 @RequestParam String tag,
                                 @RequestParam String message,
                                 @RequestParam int delayLevel) {
        try {
            SendResult result = producerService.sendDelayMessage(topic, tag, message, delayLevel);
            return "Delay message sent successfully! MsgId: " + result.getMsgId();
        } catch (Exception e) {
            return "Failed to send delay message: " + e.getMessage();
        }
    }
}