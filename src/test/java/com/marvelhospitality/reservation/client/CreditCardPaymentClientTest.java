package com.marvelhospitality.reservation.client;

import com.marvelhospitality.reservation.exception.CreditCardPaymentFailedException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.RestTemplateBuilder;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

@RestClientTest(CreditCardPaymentClient.class)
@Import(CreditCardPaymentClientTest.TestConfig.class)
class CreditCardPaymentClientTest {

    @Autowired
    private CreditCardPaymentClient client;

    @Autowired
    private MockRestServiceServer server;

    @TestConfiguration
    static class TestConfig {
        @Bean
        public RestTemplate restTemplate(RestTemplateBuilder builder) {
            return builder.build();
        }
    }

    @Test
    void isPaymentConfirmedPositiveResponse() {
        server.expect(requestTo("http://localhost:9090/host/credit-card-payment-api/payment-status"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("""
              {"lastUpdateDate": "2026-05-05T10:00:00Z","status": "CONFIRMED"}
              """, MediaType.APPLICATION_JSON));

        assertTrue(client.isPaymentConfirmed("X35"));
    }

    @Test
    void isPaymentConfirmedNegativeResponse() {
        server.expect(requestTo("http://localhost:9090/host/credit-card-payment-api/payment-status"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("""
              {"lastUpdateDate": "2026-05-05T10:00:00Z","status": "REJECTED"}
              """, MediaType.APPLICATION_JSON));

        assertFalse(client.isPaymentConfirmed("X35"));
    }

    @Test
    void isPaymentConfirmed400ErrorResponse() {
        server.expect(requestTo("http://localhost:9090/host/credit-card-payment-api/payment-status"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withResourceNotFound().body("""
              {"error": "Payment Not Found"}
              """).contentType(MediaType.APPLICATION_JSON));

        assertThrows(CreditCardPaymentFailedException.class, () -> client.isPaymentConfirmed("X35"));
    }

    @Test
    void isPaymentConfirmed500ErrorResponse() {
        server.expect(requestTo("http://localhost:9090/host/credit-card-payment-api/payment-status"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withServerError().body("""
              {"error": "Credit card expired"}
              """).contentType(MediaType.APPLICATION_JSON));

        assertThrows(CreditCardPaymentFailedException.class, () -> client.isPaymentConfirmed("X35"));
    }

    @Test
    void isPaymentConfirmedServiceNotFoundResponse() {
        server.expect(requestTo("http://localhost:9090/host/credit-card-payment-api/payment-status"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withResourceNotFound());

        assertThrows(CreditCardPaymentFailedException.class, () -> client.isPaymentConfirmed("X35"));
    }


}



