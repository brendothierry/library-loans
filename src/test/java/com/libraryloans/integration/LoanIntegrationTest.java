package com.libraryloans.integration;

import com.libraryloans.domain.Book;
import com.libraryloans.entity.BookEntity;
import com.libraryloans.domain.BookStatus;
import com.libraryloans.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class LoanIntegrationTest {

    @Autowired
    private BookRepository bookRepository;

    @Test
    void deveCarregarLivrosNoStartup() {
        long count = bookRepository.count();
        assertTrue(count > 0, "Livros deveriam ser carregados pelo ApplicationRunner");
    }

    @Test
    void deveSalvarLivroNoBanco() {
        Book book = new Book();
        book.setTitle("Teste Livro");
        book.setStatus(BookStatus.AVAILABLE);

        Book saved = bookRepository.save(book);

        assertNotNull(saved.getId(), "O ID do livro salvo não deve ser nulo");
        assertEquals(BookStatus.AVAILABLE, saved.getStatus());
        assertEquals("Teste Livro", saved.getTitle());
    }
}