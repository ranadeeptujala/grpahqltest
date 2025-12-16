package com.example.graphqldemo.controller;

import com.example.graphqldemo.dto.BookInput;
import com.example.graphqldemo.entity.Author;
import com.example.graphqldemo.entity.Book;
import com.example.graphqldemo.repository.AuthorRepository;
import com.example.graphqldemo.repository.BookRepository;
import com.example.graphqldemo.service.BookEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.BatchMapping;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class BookController {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final BookEventPublisher bookEventPublisher;  // For subscriptions

    // Query mappings
    @QueryMapping
    public List<Book> allBooks() {
        return bookRepository.findAll();
    }

    @QueryMapping
    public Book bookById(@Argument Long id) {
        return bookRepository.findById(id).orElse(null);
    }

    @QueryMapping
    public List<Book> booksByAuthor(@Argument Long authorId) {
        return bookRepository.findByAuthorId(authorId);
    }

    // BatchMapping for nested author field - SOLVES N+1 PROBLEM!
    // Instead of N queries, this batches all author IDs into ONE query
    @BatchMapping(typeName = "Book", field = "author")
    public Map<Book, Author> getAuthors(List<Book> books) {
        // 1. Collect all unique author IDs from books
        List<Long> authorIds = books.stream()
                .filter(book -> book.getAuthor() != null)
                .map(book -> book.getAuthor().getId())
                .distinct()
                .collect(Collectors.toList());
        
        // 2. Fetch ALL authors in ONE query: SELECT * FROM authors WHERE id IN (...)
        List<Author> authors = authorRepository.findAllByIdIn(authorIds);
        
        // 3. Create a map of authorId -> Author for quick lookup
        Map<Long, Author> authorMap = authors.stream()
                .collect(Collectors.toMap(Author::getId, Function.identity()));
        
        // 4. Map each book to its author
        return books.stream()
                .collect(Collectors.toMap(
                        Function.identity(),
                        book -> book.getAuthor() != null 
                                ? authorMap.getOrDefault(book.getAuthor().getId(), null)
                                : null
                ));
    }

    // Mutation mappings
    @MutationMapping
    public Book createBook(@Argument BookInput input) {
        Book book = Book.builder()
                .title(input.getTitle())
                .isbn(input.getIsbn())
                .pageCount(input.getPageCount())
                .publishedYear(input.getPublishedYear())
                .build();

        if (input.getAuthorId() != null) {
            Author author = authorRepository.findById(input.getAuthorId()).orElse(null);
            book.setAuthor(author);
        }

        Book savedBook = bookRepository.save(book);
        
        // 🔔 Publish event for subscriptions!
        bookEventPublisher.publishBookCreated(savedBook);
        
        return savedBook;
    }

    @MutationMapping
    public Book updateBook(@Argument Long id, @Argument BookInput input) {
        return bookRepository.findById(id)
                .map(book -> {
                    book.setTitle(input.getTitle());
                    book.setIsbn(input.getIsbn());
                    book.setPageCount(input.getPageCount());
                    book.setPublishedYear(input.getPublishedYear());

                    if (input.getAuthorId() != null) {
                        Author author = authorRepository.findById(input.getAuthorId()).orElse(null);
                        book.setAuthor(author);
                    }

                    Book updatedBook = bookRepository.save(book);
                    
                    // 🔔 Publish event for subscriptions!
                    bookEventPublisher.publishBookUpdated(updatedBook);
                    
                    return updatedBook;
                })
                .orElse(null);
    }

    @MutationMapping
    public Boolean deleteBook(@Argument Long id) {
        if (bookRepository.existsById(id)) {
            bookRepository.deleteById(id);
            
            // 🔔 Publish event for subscriptions!
            bookEventPublisher.publishBookDeleted(id);
            
            return true;
        }
        return false;
    }
}

