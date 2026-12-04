package com.itmonitoring.notificationservice.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.listener.CommonErrorHandler;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaConsumerConfiguration {

    private static final Logger log = LoggerFactory.getLogger(KafkaConsumerConfiguration.class);

    @Bean
    CommonErrorHandler notificationKafkaErrorHandler() {
        return new DefaultErrorHandler((record, exception) -> log.error(
                "Skipping notification after retries: topic={} partition={} offset={}",
                record.topic(), record.partition(), record.offset(), exception), new FixedBackOff(1_000L, 3L));
    }
}
