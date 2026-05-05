package com.marvelhospitality.reservation.dto;

import com.marvelhospitality.reservation.domain.ReservationStatus;

public record ReservationResponse(
        String reservationId,
        ReservationStatus reservationStatus
) {}
