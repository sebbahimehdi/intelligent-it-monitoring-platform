package com.itmonitoring.aiagentservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

import tools.jackson.databind.json.JsonMapper;

@Component
public class DecisionPublisher {

    private static final Logger log = LoggerFactory.getLogger(DecisionPublisher.class);

    private final KafkaTemplate<String, String> kafka;
    private final String topic;
    private final long sendTimeoutMillis;
    private final JsonMapper mapper = JsonMapper.builder().build();

    public DecisionPublisher(KafkaTemplate<String, String> kafka,
                             @Value("${agent.decisions-topic}") String topic,
                             @Value("${agent.publish-timeout:10s}") Duration sendTimeout) {
        this.kafka = kafka;
        this.topic = topic;
        this.sendTimeoutMillis = sendTimeout.toMillis();
    }

    public void publish(Decision decision) {
        try {
            kafka.send(topic, decision.device(), mapper.writeValueAsString(decision))
                    .get(sendTimeoutMillis, TimeUnit.MILLISECONDS);
            log.info("Published decision for incident {} to {}", decision.incidentId(), topic);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Interrupted while publishing decision for incident {}", decision.incidentId(), e);
            throw new IllegalStateException("Interrupted while publishing decision", e);
        } catch (Exception e) {
            log.error("Could not publish decision for incident {}", decision.incidentId(), e);
            throw new IllegalStateException("Could not publish decision", e);
        }
    }
}
