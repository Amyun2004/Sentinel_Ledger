package com.sentinel.ledger.api.dto;

import com.sentinel.ledger.domain.TransactionStatus;


import java.time.OffsetDateTime;
import java.util.UUID;

public record TransactionResponse(

        UUID id,
        TransactionStatus status,
        OffsetDateTime createdAt

    ){}
