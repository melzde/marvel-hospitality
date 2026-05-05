package com.marvelhospitality.reservation.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.MockMvcPrint;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(print = MockMvcPrint.NONE)
@ExtendWith(SpringExtension.class)
class ReservationControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    public void confirmReservation() throws Exception {
        mockMvc.perform(post("/api/reservation/confirm")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "customerName":"Test user",
                            "roomNumber":102,
                            "startDate":"2026-05-10",
                            "endDate":"2026-05-15",
                            "roomSegment":"MEDIUM",
                            "paymentMethod":"BANK_TRANSFER",
                            "paymentReference":"REF25"
                        }"""))
                .andExpect(status().is2xxSuccessful())
                .andExpect(jsonPath("$.reservationStatus").value("PENDING_PAYMENT"))
                .andExpect(jsonPath("$.reservationId").isNotEmpty());
    }
}
