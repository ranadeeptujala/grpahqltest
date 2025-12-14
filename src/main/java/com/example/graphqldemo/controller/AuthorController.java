package com.example.graphqldemo.controller;

import com.example.graphqldemo.dto.AuthorInput;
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

    // Schema mapping for nested books field
    @SchemaMapping(typeName = "Author", field = "books")
    public List<Book> getBooks(Author author) {
        return bookRepository.findByAuthorId(author.getId());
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

