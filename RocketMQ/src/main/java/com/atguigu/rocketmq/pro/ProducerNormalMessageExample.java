/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.atguigu.rocketmq.pro;

import java.nio.charset.StandardCharsets;

import org.apache.rocketmq.client.producer.DefaultMQProducer;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.common.message.Message;
import org.apache.rocketmq.remoting.common.RemotingHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ProducerNormalMessageExample {
    private static final Logger log = LoggerFactory.getLogger(ProducerNormalMessageExample.class);

    private ProducerNormalMessageExample() {
    }

    public static void main(String[] args) throws Exception {
        // 实例化消息生产者Producer
        DefaultMQProducer producer = new DefaultMQProducer("producer_group");
        
        // 设置NameServer的地址
        producer.setNamesrvAddr("localhost:9876");
        
        // 启动Producer实例
        producer.start();
        
        try {
            // 发送10条消息
            for (int i = 0; i < 10; i++) {
                // 创建消息，并指定Topic，Tag和消息体
                Message message = new Message(
                    "yourNormalTopic",                          // Topic
                    "yourMessageTagA",                          // Tag
                    ("yourMessageKey-" + i),                   // Keys
                    ("This is a normal message for Apache RocketMQ " + i).getBytes(StandardCharsets.UTF_8) // 消息体
                );
                
                // 发送消息到一个Broker
                SendResult sendResult = producer.send(message);
                log.info("Send message successfully, messageId={}, sendStatus={}", 
                    sendResult.getMsgId(), sendResult.getSendStatus());
            }
        } catch (Exception e) {
            log.error("Failed to send message", e);
        } finally {
            // 关闭生产者
            producer.shutdown();
        }
    }
}