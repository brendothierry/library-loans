package com.libraryloans.messaging;

import com.libraryloans.dto.LoanRequest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class LoanProducer {

    private static final String TOPIC = "loan-requests";
    private final KafkaTemplate<String, LoanRequest> kafkaTemplate;

    public LoanProducer(KafkaTemplate<String, LoanRequest> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendLoanRequest(LoanRequest request) {
        kafkaTemplate.send(TOPIC, request.requestId(), request);
        System.out.println("Enviado para Kafka: " + request.requestId());
    }
}
