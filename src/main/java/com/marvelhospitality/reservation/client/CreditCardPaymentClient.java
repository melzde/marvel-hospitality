package com.marvelhospitality.reservation.client;

import com.marvelhospitality.reservation.client.payment.model.ErrorResponse;
import com.marvelhospitality.reservation.client.payment.model.PaymentStatusResponse;
import com.marvelhospitality.reservation.client.payment.model.PaymentStatusRetrievalRequest;
import com.marvelhospitality.reservation.exception.CreditCardPaymentFailedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.ObjectMapper;


@Service
public class CreditCardPaymentClient {
    public static final String CONFIRMED = "CONFIRMED";
    private static final Logger log = LoggerFactory.getLogger(CreditCardPaymentClient.class);
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final String paymentServiceUrl;

    public CreditCardPaymentClient(
            ObjectMapper objectMapper,
            @Value("${credit-card-payment-service.url}") String paymentServiceUrl,
            RestTemplate restTemplate) {
        this.objectMapper = objectMapper;
        this.paymentServiceUrl = paymentServiceUrl;
        this.restTemplate = restTemplate;
    }

    /**
     * Check if payment is confirmed
     * @param paymentReference Payment reference
     * @return true if payment was confirmed
     */
    public boolean isPaymentConfirmed(String paymentReference) {
        var request = new PaymentStatusRetrievalRequest();
        request.setPaymentReference(paymentReference);
        try {
            ResponseEntity<PaymentStatusResponse> response = restTemplate.postForEntity(
                    paymentServiceUrl, request,PaymentStatusResponse.class);
            var body = response.getBody();
            return CONFIRMED.equals(body != null ? body.getStatus() : null);
        } catch (HttpClientErrorException|HttpServerErrorException ex){
            logException(ex.getStatusCode(), ex.getMessage(), ex.getResponseBodyAsByteArray());
            throw new CreditCardPaymentFailedException(ex.getMessage());
        }
    }

    private void logException(HttpStatusCode statusCode, String message, byte[] body){
        var error = body.length > 0 ? objectMapper.readValue(body, ErrorResponse.class).getError() : message;
        log.info("Payment service failed ({}): {}", statusCode.value(), error);
    }

}
