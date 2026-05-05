package com.marvelhospitality.reservation.exception;

public class CreditCardPaymentFailedException extends RuntimeException {
    public CreditCardPaymentFailedException() {
    }

    public CreditCardPaymentFailedException(String message) {
        super(message);
    }
}
