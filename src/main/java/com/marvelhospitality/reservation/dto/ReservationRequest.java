package com.marvelhospitality.reservation.dto;

import com.marvelhospitality.reservation.domain.PaymentMethod;
import com.marvelhospitality.reservation.domain.RoomSegment;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record ReservationRequest(
        @NotBlank(message = "customerName is null or empty")
        String customerName,

        @NotNull(message = "roomNumber is null")
        @Positive(message = "roomNumber must be positive number")
        Integer roomNumber,

        @NotNull(message = "startDate is null")
        @FutureOrPresent(message = "startDate must not be in past")
        LocalDate startDate,

        @NotNull(message = "endDate is null")
        @Future(message = "endDate must be future")
        LocalDate endDate,

        @NotNull(message = "roomSegment is null")
        RoomSegment roomSegment,

        @NotNull(message = "paymentMethod is null")
        PaymentMethod paymentMethod,

        String paymentReference
) {
}
