package com.example.graphqldemo.service;

import com.example.graphqldemo.entity.Book;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

/**
 * Service for publishing book events for GraphQL Subscriptions.
 * Uses Reactor Sinks to create hot streams that multiple subscribers can listen to.
 */
@Service
public class BookEventPublisher {

    // Sinks for different event types
    // multicast() allows multiple subscribers
    // onBackpressureBuffer() handles slow subscribers
    
    private final Sinks.Many<Book> bookCreatedSink = Sinks.many().multicast().onBackpressureBuffer();
    private final Sinks.Many<Book> bookUpdatedSink = Sinks.many().multicast().onBackpressureBuffer();
    private final Sinks.Many<Long> bookDeletedSink = Sinks.many().multicast().onBackpressureBuffer();

    // ==================== PUBLISH METHODS ====================
    // Called by mutations to emit events

    /**
     * Publish event when a book is created
     */
    public void publishBookCreated(Book book) {
        bookCreatedSink.tryEmitNext(book);
    }

    /**
     * Publish event when a book is updated
     */
    public void publishBookUpdated(Book book) {
        bookUpdatedSink.tryEmitNext(book);
    }

    /**
     * Publish event when a book is deleted
     */
    public void publishBookDeleted(Long bookId) {
        bookDeletedSink.tryEmitNext(bookId);
    }

    // ==================== SUBSCRIBE METHODS ====================
    // Called by subscription resolvers to get streams

    /**
     * Get stream of newly created books
     */
    public Flux<Book> getBookCreatedStream() {
        return bookCreatedSink.asFlux();
    }

    /**
     * Get stream of updated books
     */
    public Flux<Book> getBookUpdatedStream() {
        return bookUpdatedSink.asFlux();
    }

    /**
     * Get stream of deleted book IDs
     */
    public Flux<Long> getBookDeletedStream() {
        return bookDeletedSink.asFlux();
    }

    /**
     * Get stream of books created by a specific author
     */
    public Flux<Book> getBooksByAuthorCreatedStream(Long authorId) {
        return bookCreatedSink.asFlux()
                .filter(book -> book.getAuthor() != null 
                        && book.getAuthor().getId().equals(authorId));
    }
}
