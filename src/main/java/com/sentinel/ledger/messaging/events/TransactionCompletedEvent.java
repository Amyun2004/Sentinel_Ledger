package com.sentinel.ledger.messaging.events;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record TransactionCompletedEvent(
        UUID transactionId,
        String sourceAccount,
        String destAccount,
        BigDecimal amount,
        String currency,
        OffsetDateTime occurredAt

) {

}
