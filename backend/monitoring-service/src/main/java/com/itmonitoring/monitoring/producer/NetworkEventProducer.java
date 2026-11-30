package com.itmonitoring.monitoring.producer;

import com.itmonitoring.monitoring.dto.NetworkEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class NetworkEventProducer {

    private static final Logger log = LoggerFactory.getLogger(NetworkEventProducer.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String topic;
    private final long sendTimeoutMillis;

    public NetworkEventProducer(
            KafkaTemplate<String, String> kafkaTemplate,
            @Value("${monitoring.kafka.topic}") String topic,
            @Value("${monitoring.kafka.send-timeout:10s}") java.time.Duration sendTimeout
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
        this.sendTimeoutMillis = sendTimeout.toMillis();
    }

    public void publish(NetworkEvent event, String json) {
        try {
            kafkaTemplate.send(topic, event.device(), json).get(sendTimeoutMillis, TimeUnit.MILLISECONDS);
            log.info("Published network event: topic={} device={} eventId={}", topic, event.device(), event.eventId());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            log.error("Interrupted while publishing network event: topic={} device={} eventId={}",
                    topic, event.device(), event.eventId(), exception);
            throw new KafkaPublishException("Interrupted while publishing event " + event.eventId(), exception);
        } catch (Exception exception) {
            log.error("Failed to publish network event: topic={} device={} eventId={}",
                    topic, event.device(), event.eventId(), exception);
            throw new KafkaPublishException("Kafka publish failed for event " + event.eventId(), exception);
        }
    }

    public static class KafkaPublishException extends RuntimeException {
        public KafkaPublishException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
