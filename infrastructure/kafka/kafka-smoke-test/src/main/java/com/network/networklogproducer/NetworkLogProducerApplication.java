package com.network.networklogproducer;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.annotation.EnableKafka;

@EnableKafka
@SpringBootApplication(exclude = {
        DataSourceAutoConfiguration.class,
        HibernateJpaAutoConfiguration.class
})
public class NetworkLogProducerApplication {

    public static void main(String[] args) {
        SpringApplication.run(NetworkLogProducerApplication.class, args);
    }

    @Bean
    CommandLineRunner testKafka(NetworkLogProducer producer) {
        return args -> {
            producer.sendLog(
                    "{\"device\":\"Router-01\",\"event\":\"INTERFACE_DOWN\",\"severity\":\"WARNING\"}"
            );
        };
    }

}