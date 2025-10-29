package com.libraryloans;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.libraryloans.domain.Book;
import com.libraryloans.domain.BookStatus;
import com.libraryloans.repository.BookRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@SpringBootApplication
public class LibraryLoansApplication {
    public static void main(String[] args) {
        SpringApplication.run(LibraryLoansApplication.class, args);
    }

    @Bean
    ApplicationRunner runner(BookRepository bookRepository) {
        return args -> {
            if (bookRepository.count() > 0) return;
            try (InputStream inputStream = getClass().getResourceAsStream("/books.json")) {
                if (inputStream == null) {
                    System.err.println("Arquivo books.json não encontrado em resources/");
                    return;
                }

                ObjectMapper mapper = new ObjectMapper()
                        .configure(MapperFeature.ACCEPT_CASE_INSENSITIVE_ENUMS, true);

                List<Book> books = mapper.readValue(inputStream, new TypeReference<>() {
                });
                books.forEach(b -> {
                    if (b.getStatus() == null) b.setStatus(BookStatus.AVAILABLE);
                });
                bookRepository.saveAll(books);
            }
        };
    }

}
