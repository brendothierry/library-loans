package com.libraryloans.controller;

import com.libraryloans.domain.Loan;
import com.libraryloans.dto.LoanRequest;
import com.libraryloans.dto.LoanResult;
import com.libraryloans.messaging.LoanProducer;
import com.libraryloans.repository.LoanRepository;
import com.libraryloans.service.LoanService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class LoanController {

    private final LoanService loanService;
    private final LoanProducer loanProducer;
    private final LoanRepository loanRepository;

    public LoanController(LoanService loanService, LoanProducer loanProducer, LoanRepository loanRepository) {
        this.loanService = loanService;
        this.loanProducer = loanProducer;
        this.loanRepository = loanRepository;
    }

    @PostMapping("/loans")
    public ResponseEntity<String> createLoans(@RequestBody LoanRequest request) {
        loanProducer.sendLoanRequest(request);
        return ResponseEntity.accepted().body("Lote " + request.requestId() + " enviado para processamento assíncrono.");
    }

    @GetMapping("/books/{id}/loans")
    public ResponseEntity<List<Loan>> getLoansByBookId(@PathVariable("id") Long id) {
        List<Loan> loans = loanRepository.findByBookId(id);
        return ResponseEntity.ok(loans);
    }

    @GetMapping("/loans/{id}")
    public ResponseEntity<Loan> getLoanById(@PathVariable("id") Long id) {
        return loanRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
