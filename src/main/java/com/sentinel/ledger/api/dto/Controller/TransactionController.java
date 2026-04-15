package com.sentinel.ledger.api.dto.Controller;


import com.sentinel.ledger.api.dto.TransactionRequest;
import com.sentinel.ledger.api.dto.TransactionResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    @PostMapping
    public ResponseEntity<TransactionResponse> createTransaction(
            @RequestHeader(value = "Idempotency-Key") String idempotencyKey,
            @RequestBody @Valid TransactionRequest request
            ){

        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

}
