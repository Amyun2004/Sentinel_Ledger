package com.sentinel.ledger.service;

import com.sentinel.ledger.domain.Transaction;

public record TransactionPersistedEvent(
        Transaction transaction
) {
}
