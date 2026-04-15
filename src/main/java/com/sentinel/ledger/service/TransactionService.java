package com.sentinel.ledger.service;

import com.sentinel.ledger.api.dto.TransactionRequest;
import com.sentinel.ledger.api.dto.TransactionResponse;
import com.sentinel.ledger.cache.IdempotencyService;
import com.sentinel.ledger.domain.Transaction;
import com.sentinel.ledger.domain.TransactionStatus;
import com.sentinel.ledger.exception.DuplicateTransactionException;
import com.sentinel.ledger.messaging.TransactionEventPublisher;
import com.sentinel.ledger.messaging.events.TransactionCompletedEvent;
import com.sentinel.ledger.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
public class TransactionService {

    private static final Logger log = LoggerFactory.getLogger(TransactionService.class);

    private final TransactionRepository transactionRepository;
    private final IdempotencyService idempotencyService;
    private final TransactionEventPublisher transactionEventPublisher;
    private final ApplicationEventPublisher applicationEventPublisher;

    public TransactionService(TransactionRepository transactionRepository,
                              IdempotencyService idempotencyService,
                              TransactionEventPublisher transactionEventPublisher,
                              ApplicationEventPublisher applicationEventPublisher) {
        this.transactionRepository = transactionRepository;
        this.idempotencyService = idempotencyService;
        this.transactionEventPublisher = transactionEventPublisher;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Transactional
    public TransactionResponse process(String idempotencyKey, TransactionRequest request) {

        // 1. Fast-path duplicate check via Redis
        if (idempotencyService.exists(idempotencyKey)) {
            throw new DuplicateTransactionException(
                    "Idempotency key already processed: " + idempotencyKey);
        }

        // 2. Build the entity
        Transaction transaction = Transaction.builder()
                .id(UUID.randomUUID())
                .idempotencyKey(idempotencyKey)
                .sourceAccount(request.sourceAccount())
                .destAccount(request.destAccount())
                .amount(request.amount())
                .currency(request.currency())
                .status(TransactionStatus.COMPLETED)
                .createdAt(OffsetDateTime.now())   // <-- add this line
                .build();

        // 3. Persist — DB unique constraint is the real idempotency guarantee
        Transaction saved;
        try {
            saved = transactionRepository.save(transaction);
        } catch (DataIntegrityViolationException ex) {
            log.warn("Race condition: idempotency key {} won by concurrent request", idempotencyKey);
            throw new DuplicateTransactionException(
                    "Idempotency key already processed: " + idempotencyKey);
        }

        // 4. Mark Redis so future duplicates hit the fast path
        idempotencyService.markProcessed(idempotencyKey, saved.getId());

        // 5. Publish internal Spring event; Kafka publish happens after commit
        applicationEventPublisher.publishEvent(new TransactionPersistedEvent(saved));

        log.info("Transaction created: id={}, idempotencyKey={}, amount={} {}",
                saved.getId(), idempotencyKey, saved.getAmount(), saved.getCurrency());

        // 6. Return the response
        return new TransactionResponse(saved.getId(), saved.getStatus(), saved.getCreatedAt());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTransactionPersisted(TransactionPersistedEvent event) {
        Transaction tx = event.transaction();
        TransactionCompletedEvent kafkaEvent = new TransactionCompletedEvent(
                tx.getId(),
                tx.getSourceAccount(),
                tx.getDestAccount(),
                tx.getAmount(),
                tx.getCurrency(),
                tx.getCreatedAt()
        );
        transactionEventPublisher.publish(kafkaEvent);
    }
}