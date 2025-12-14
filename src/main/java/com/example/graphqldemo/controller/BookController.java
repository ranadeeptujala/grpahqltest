package com.example.graphqldemo.controller;

import com.example.graphqldemo.dto.BookInput;
import com.example.graphqldemo.entity.Author;
import com.example.graphqldemo.entity.Book;
import com.example.graphqldemo.repository.AuthorRepository;
import com.example.graphqldemo.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class BookController {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;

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

    // Schema mapping for nested author field
    @SchemaMapping(typeName = "Book", field = "author")
    public Author getAuthor(Book book) {
        if (book.getAuthor() == null) {
            return null;
        }
        return authorRepository.findById(book.getAuthor().getId()).orElse(null);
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

        return bookRepository.save(book);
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

                    return bookRepository.save(book);
                })
                .orElse(null);
    }

    @MutationMapping
    public Boolean deleteBook(@Argument Long id) {
        if (bookRepository.existsById(id)) {
            bookRepository.deleteById(id);
            return true;
        }
        return false;
    }
}

