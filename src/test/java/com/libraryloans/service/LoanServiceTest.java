package com.libraryloans.service;

import com.libraryloans.domain.Book;
import com.libraryloans.domain.Loan;
import com.libraryloans.dto.LoanRequest;
import com.libraryloans.dto.LoanRequestItem;
import com.libraryloans.dto.LoanResult;
import com.libraryloans.dto.LoanResultItem;
import com.libraryloans.domain.BookStatus;
import com.libraryloans.repository.BookRepository;
import com.libraryloans.repository.LoanRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LoanServiceTest {

    private LoanRepository loanRepository;
    private BookRepository bookRepository;
    private CacheService cacheService;
    private LoanService loanService;

    @BeforeEach
    void setup() {
        loanRepository = mock(LoanRepository.class);
        bookRepository = mock(BookRepository.class);
        cacheService = mock(CacheService.class);
        loanService = new LoanService(loanRepository, bookRepository, cacheService);
    }

    @Test
    void deveCriarEmprestimoValido() {
        LoanRequest request = new LoanRequest("req1",
                List.of(new LoanRequestItem(1L, LocalDate.now(), LocalDate.now().plusDays(2))));

        Book book = new Book();
        book.setId(1L);
        book.setStatus(BookStatus.AVAILABLE);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        LoanResult result = loanService.processLoans(request);

        assertEquals(1, result.results().size());
        LoanResultItem item = result.results().get(0);
        assertTrue(item.success());
        assertEquals("Loan request accepted.", item.message());
        verify(loanRepository, times(1)).save(any(Loan.class));
    }

    @Test
    void naoDeveEmprestarLivroRetirado() {
        LoanRequest request = new LoanRequest("req2",
                List.of(new LoanRequestItem(2L, LocalDate.now(), LocalDate.now().plusDays(1))));

        Book book = new Book();
        book.setId(2L);
        book.setStatus(BookStatus.RETIRED);

        when(bookRepository.findById(2L)).thenReturn(Optional.of(book));

        LoanResult result = loanService.processLoans(request);

        assertFalse(result.results().get(0).success());
        assertEquals("Book is retired and cannot be borrowed.", result.results().get(0).message());
        verify(loanRepository, never()).save(any());
    }
}