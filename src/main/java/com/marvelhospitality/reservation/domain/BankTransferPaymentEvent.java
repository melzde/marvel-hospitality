package com.marvelhospitality.reservation.domain;

import java.math.BigDecimal;

public record BankTransferPaymentEvent(
        String paymentId,
        String debtorAccountnumber,
        BigDecimal amountReceived,
        String transactionDescription
) {
    public String getReservationId() {
        return transactionDescription.split(" ")[1];
    }
}
