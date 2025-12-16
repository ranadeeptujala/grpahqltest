package com.example.graphqldemo.controller;

import com.example.graphqldemo.dto.AuthorInput;
import com.example.graphqldemo.entity.Author;
import com.example.graphqldemo.entity.Book;
import com.example.graphqldemo.repository.AuthorRepository;
import com.example.graphqldemo.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.BatchMapping;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class AuthorController {

    private final AuthorRepository authorRepository;
    private final BookRepository bookRepository;

    // Query mappings
    @QueryMapping
    public List<Author> allAuthors() {
        return authorRepository.findAll();
    }

    @QueryMapping
    public Author authorById(@Argument Long id) {
        return authorRepository.findById(id).orElse(null);
    }

    // BatchMapping for nested books field - SOLVES N+1 PROBLEM!
    // Instead of N queries, this batches all author IDs into ONE query
    @BatchMapping(typeName = "Author", field = "books")
    public Map<Author, List<Book>> getBooks(List<Author> authors) {
        // 1. Collect all author IDs
        List<Long> authorIds = authors.stream()
                .map(Author::getId)
                .collect(Collectors.toList());
        
        // 2. Fetch ALL books for ALL authors in ONE query
        // SELECT * FROM books WHERE author_id IN (...)
        List<Book> allBooks = bookRepository.findAllByAuthorIdIn(authorIds);
        
        // 3. Group books by author ID
        Map<Long, List<Book>> booksByAuthorId = allBooks.stream()
                .collect(Collectors.groupingBy(book -> book.getAuthor().getId()));
        
        // 4. Map each author to their books
        return authors.stream()
                .collect(Collectors.toMap(
                        author -> author,
                        author -> booksByAuthorId.getOrDefault(author.getId(), List.of())
                ));
    }

    // Mutation mappings
    @MutationMapping
    public Author createAuthor(@Argument AuthorInput input) {
        Author author = Author.builder()
                .firstName(input.getFirstName())
                .lastName(input.getLastName())
                .email(input.getEmail())
                .build();

        return authorRepository.save(author);
    }

    @MutationMapping
    public Author updateAuthor(@Argument Long id, @Argument AuthorInput input) {
        return authorRepository.findById(id)
                .map(author -> {
                    author.setFirstName(input.getFirstName());
                    author.setLastName(input.getLastName());
                    author.setEmail(input.getEmail());
                    return authorRepository.save(author);
                })
                .orElse(null);
    }

    @MutationMapping
    public Boolean deleteAuthor(@Argument Long id) {
        if (authorRepository.existsById(id)) {
            authorRepository.deleteById(id);
            return true;
        }
        return false;
    }
}

