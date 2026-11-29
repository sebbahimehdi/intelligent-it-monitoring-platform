package com.network.networklogproducer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class NetworkLogConsumer {

    @KafkaListener(
            topics = "network-logs",
            groupId = "network-log-consumer-group"
    )
    public void consumeLog(String message) {

        System.out.println("Received network log: " + message);

    }
}