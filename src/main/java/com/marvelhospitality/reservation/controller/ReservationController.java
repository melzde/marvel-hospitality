package com.marvelhospitality.reservation.controller;

import com.marvelhospitality.reservation.dto.ReservationRequest;
import com.marvelhospitality.reservation.dto.ReservationResponse;
import com.marvelhospitality.reservation.exception.CreditCardPaymentFailedException;
import com.marvelhospitality.reservation.exception.ValidationException;
import com.marvelhospitality.reservation.service.ReservationService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reservation")
public class ReservationController {

    private final ReservationService service;

    ReservationController(ReservationService service) {
        this.service = service;
    }

    @PostMapping("/confirm")
    public ResponseEntity<ReservationResponse> confirmReservation(@RequestBody @Valid ReservationRequest request){
        var reservation = service.createReservation(request);
        var response = service.confirmReservation(reservation);
        return ResponseEntity.ok(response);
    }
}

@RestControllerAdvice
class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(value = {
            MethodArgumentNotValidException.class,
            ValidationException.class,
            CreditCardPaymentFailedException.class
    })
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<Void> handleValidationErrors(Exception ex) {
        log.error(ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
    }
}
