package com.sentinel.ledger.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KafkaConfig {

    public static final String TRANSACTIONS_COMPLETED_TOPIC = "transactions.completed.v1";
    @Bean
    public NewTopic completedTransactionsTopic(){
        return new NewTopic(TRANSACTIONS_COMPLETED_TOPIC, 3, (short) 1);
    }

}
