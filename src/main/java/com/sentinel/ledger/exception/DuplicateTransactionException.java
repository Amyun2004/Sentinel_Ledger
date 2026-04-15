package com.sentinel.ledger.exception;

public class DuplicateTransactionException extends RuntimeException {

    //Constructor that takes in custom message
    public DuplicateTransactionException(String message){

        // Passing the baton and the message to the parent RuntimeException class
        super(message);

    }

}
