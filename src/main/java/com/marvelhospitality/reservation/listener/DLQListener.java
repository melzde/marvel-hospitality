package com.marvelhospitality.reservation.listener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Component
public class DLQListener {
    private static final Logger log = LoggerFactory.getLogger(DLQListener.class);

    @KafkaListener(
            topics = "${marvel.kafka.bank-transfer.topic}-dlt",
            groupId = "${marvel.kafka.bank-transfer.groupid}",
            containerFactory = "dltKafkaContainerFactory"
    )
    public void listen(
            byte[] payload,
            @Header(KafkaHeaders.DLT_EXCEPTION_MESSAGE) String error,
            @Header(KafkaHeaders.DLT_ORIGINAL_TOPIC) String originalTopic) {
        log.error("DLQ message: Topic: {}, Error: {}, Payload: {}", originalTopic, error, new String(payload));
        // Alert
    }

}
