package com.libraryloans.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.libraryloans.domain.Book;
import com.libraryloans.repository.BookRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;

import java.io.InputStream;
import java.util.List;

public class BookLoaderService implements ApplicationRunner {

    private final BookRepository bookRepository;
    private final ObjectMapper mapper = new ObjectMapper();

    public BookLoaderService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (bookRepository.count() == 0) {
            InputStream inputStream = getClass().getResourceAsStream("./books.json");
            List<Book> books = mapper.readValue(inputStream, new TypeReference<>() {});
            bookRepository.saveAll(books);
            System.out.println("100 livros carregados com sucesso no banco!");
        }
    }
}
