package com.sentinel.ledger.messaging;

import com.sentinel.ledger.config.KafkaConfig;
import com.sentinel.ledger.messaging.events.TransactionCompletedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class TransactionEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(TransactionEventPublisher.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public TransactionEventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(TransactionCompletedEvent event) {
        String key = event.transactionId().toString();

        kafkaTemplate.send(KafkaConfig.TRANSACTIONS_COMPLETED_TOPIC, key, event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish TransactionCompletedEvent for transaction {}",
                                event.transactionId(), ex);
                    } else {
                        log.info("Published TransactionCompletedEvent for transaction {} to partition {} offset {}",
                                event.transactionId(),
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                    }
                });
    }
}