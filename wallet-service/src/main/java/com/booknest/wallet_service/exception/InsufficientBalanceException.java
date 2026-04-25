package com.booknest.wallet_service.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InsufficientBalanceException extends RuntimeException {
    public java.lang.Long walletId;

    public InsufficientBalanceException(String message) {
        super(message);
    }

    public InsufficientBalanceException(Long walletId, String message) {
        super(message);
        this.walletId = walletId;
    }
}
