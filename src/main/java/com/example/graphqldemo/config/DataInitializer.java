package com.example.graphqldemo.config;

import com.example.graphqldemo.entity.Author;
import com.example.graphqldemo.entity.Book;
import com.example.graphqldemo.repository.AuthorRepository;
import com.example.graphqldemo.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final AuthorRepository authorRepository;
    private final BookRepository bookRepository;

    @Override
    public void run(String... args) {
        // Create authors
        Author author1 = Author.builder()
                .firstName("George")
                .lastName("Orwell")
                .email("george.orwell@example.com")
                .build();
        author1 = authorRepository.save(author1);

        Author author2 = Author.builder()
                .firstName("Jane")
                .lastName("Austen")
                .email("jane.austen@example.com")
                .build();
        author2 = authorRepository.save(author2);

        Author author3 = Author.builder()
                .firstName("Ernest")
                .lastName("Hemingway")
                .email("ernest.hemingway@example.com")
                .build();
        author3 = authorRepository.save(author3);

        // Create books
        bookRepository.save(Book.builder()
                .title("1984")
                .isbn("978-0451524935")
                .pageCount(328)
                .publishedYear(1949)
                .author(author1)
                .build());

        bookRepository.save(Book.builder()
                .title("Animal Farm")
                .isbn("978-0451526342")
                .pageCount(112)
                .publishedYear(1945)
                .author(author1)
                .build());

        bookRepository.save(Book.builder()
                .title("Pride and Prejudice")
                .isbn("978-0141439518")
                .pageCount(432)
                .publishedYear(1813)
                .author(author2)
                .build());

        bookRepository.save(Book.builder()
                .title("Sense and Sensibility")
                .isbn("978-0141439662")
                .pageCount(409)
                .publishedYear(1811)
                .author(author2)
                .build());

        bookRepository.save(Book.builder()
                .title("The Old Man and the Sea")
                .isbn("978-0684801223")
                .pageCount(127)
                .publishedYear(1952)
                .author(author3)
                .build());

        System.out.println("Sample data initialized successfully!");
    }
}

