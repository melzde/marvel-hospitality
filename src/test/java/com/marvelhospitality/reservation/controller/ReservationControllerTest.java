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

import java.time.LocalDate;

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
        var date = LocalDate.now();

        mockMvc.perform(post("/api/reservation/confirm")
                .contentType(MediaType.APPLICATION_JSON)
                .content(" {\n" +
                        "    \"customerName\":\"Test user\",\n" +
                        "    \"roomNumber\":403,\n" +
                        "    \"startDate\":\""+date+"\",\n" +
                        "    \"endDate\":\""+date.plusDays(1)+"\",\n" +
                        "    \"roomSegment\":\"MEDIUM\",\n" +
                        "    \"paymentMethod\":\"BANK_TRANSFER\",\n" +
                        "    \"paymentReference\":\"REF25\"\n" +
                        "}"))
                .andExpect(status().is2xxSuccessful())
                .andExpect(jsonPath("$.reservationStatus").value("PENDING_PAYMENT"))
                .andExpect(jsonPath("$.reservationId").isNotEmpty());
    }
}
