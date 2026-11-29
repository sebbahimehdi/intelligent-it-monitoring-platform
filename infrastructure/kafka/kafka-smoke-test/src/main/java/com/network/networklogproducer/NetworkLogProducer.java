package com.network.networklogproducer;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class NetworkLogProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;

    public NetworkLogProducer(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendLog(String message) {
        kafkaTemplate.send("network-logs", message);
        System.out.println("Log sent to Kafka: " + message);
    }
}
