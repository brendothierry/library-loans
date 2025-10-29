package com.libraryloans.messaging;

import com.libraryloans.dto.LoanRequest;
import com.libraryloans.dto.LoanResult;
import com.libraryloans.service.LoanService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class LoanConsumer {

    private final LoanService loanService;
    private final KafkaTemplate<String, LoanResult> kafkaTemplate;

    public LoanConsumer(LoanService loanService, KafkaTemplate<String, LoanResult> kafkaTemplate) {
        this.loanService = loanService;
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(topics = "loan-requests", groupId = "library-loans-group")
    public void consumeLoanRequest(LoanRequest request) {
        try {
            System.out.println("Recebido requestId=" + request.requestId());
            LoanResult result = loanService.processLoans(request);

            kafkaTemplate.send("loan-results", request.requestId(), result);
            System.out.println("Resultado publicado em loan-results: " + request.requestId());
            System.out.println("Enviado para loan-results: " + result);

        } catch (Exception e) {
            kafkaTemplate.send("loan-errors", request.requestId(), null);
            System.err.println("Erro ao processar " + request.requestId() + ": " + e.getMessage());
        }

    }
}