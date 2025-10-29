package com.libraryloans.service;

import com.libraryloans.domain.Book;
import com.libraryloans.domain.Loan;
import com.libraryloans.dto.*;
import com.libraryloans.exceptions.BusinessException;
import com.libraryloans.exceptions.ResourceNotFoundException;
import com.libraryloans.repository.BookRepository;
import com.libraryloans.repository.LoanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class LoanService {

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;
    private final CacheService cacheService;

    public LoanService(LoanRepository loanRepository, BookRepository bookRepository, CacheService cacheService) {
        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
        this.cacheService = cacheService;
    }

    @Transactional
    public LoanResult processLoans(LoanRequest request) {
        List<LoanResultItem> results = request.loans().stream().map(item -> {
            try {
                // Verificar status no cache
                String cachedStatus = cacheService.getCachedBookStatus(item.book_id());
                Book book = null;

                if (item.finish_date() == null || item.start_date() == null) {
                    throw new BusinessException("Start date and finish date are required.");
                }

                if (item.finish_date().isBefore(item.start_date())) {
                    throw new BusinessException("Invalid loan period: finish date cannot be before start date.");
                }

                if (cachedStatus == null) {
                    book = bookRepository.findById(item.book_id())
                            .orElseThrow(() -> new ResourceNotFoundException("Book not found with ID: " + item.book_id()));
                    cacheService.cacheBookStatus(book);
                    cachedStatus = book.getStatus().name();
                }

                if ("RETIRED".equalsIgnoreCase(cachedStatus)) {
                    throw new BusinessException("Book is retired and cannot be borrowed.");
                }

                // Verificar último empréstimo em cache
                Loan lastLoan = cacheService.getCachedLastLoan(item.book_id());
                if (lastLoan == null) {
                    lastLoan = loanRepository.findTopByBookIdOrderByFinishDateDesc(item.book_id()).orElse(null);
                    if (lastLoan != null) cacheService.cacheLastLoan(item.book_id(), lastLoan);
                }

                if (lastLoan != null && !lastLoan.getFinishDate().isBefore(item.start_date())) {
                    throw new BusinessException("Book already loaned in this period.");
                }

                // Criar e salvar o empréstimo
                Loan loan = new Loan();
                loan.setBookId(item.book_id());
                loan.setStartDate(item.start_date());
                loan.setFinishDate(item.finish_date());
                loanRepository.save(loan);

                // Atualizar cache
                cacheService.cacheLastLoan(item.book_id(), loan);

                return new LoanResultItem(item.book_id(), true, "Loan request accepted.");

            } catch (BusinessException | ResourceNotFoundException ex) {
                return new LoanResultItem(item.book_id(), false, ex.getMessage());
            } catch (Exception ex) {
                return new LoanResultItem(item.book_id(), false, "Unexpected error: " + ex.getMessage());
            }
        }).collect(Collectors.toList());

        LoanResult result = new LoanResult(request.requestId(), results);
        System.out.println("Resultado do batch: " + result);
        return result;
    }
}
