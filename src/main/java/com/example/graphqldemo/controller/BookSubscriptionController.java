package com.example.graphqldemo.controller;

import com.example.graphqldemo.entity.Book;
import com.example.graphqldemo.service.BookEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.SubscriptionMapping;
import org.springframework.stereotype.Controller;
import reactor.core.publisher.Flux;

/**
 * GraphQL Subscription Controller
 * 
 * Subscriptions use WebSocket connections to push real-time updates to clients.
 * Each @SubscriptionMapping returns a Flux (reactive stream) that emits data
 * whenever events occur.
 */
@Controller
@RequiredArgsConstructor
public class BookSubscriptionController {

    private final BookEventPublisher bookEventPublisher;

    /**
     * Subscription: Notifies when a new book is created
     * 
     * Client subscribes with:
     * subscription {
     *     bookCreated {
     *         id
     *         title
     *         author { firstName lastName }
     *     }
     * }
     */
    @SubscriptionMapping
    public Flux<Book> bookCreated() {
        return bookEventPublisher.getBookCreatedStream();
    }

    /**
     * Subscription: Notifies when any book is updated
     * 
     * Client subscribes with:
     * subscription {
     *     bookUpdated {
     *         id
     *         title
     *     }
     * }
     */
    @SubscriptionMapping
    public Flux<Book> bookUpdated() {
        return bookEventPublisher.getBookUpdatedStream();
    }

    /**
     * Subscription: Notifies when a book is deleted
     * Returns the deleted book's ID
     * 
     * Client subscribes with:
     * subscription {
     *     bookDeleted
     * }
     */
    @SubscriptionMapping
    public Flux<Long> bookDeleted() {
        return bookEventPublisher.getBookDeletedStream();
    }

    /**
     * Subscription: Notifies for books created by a specific author
     * 
     * Client subscribes with:
     * subscription {
     *     booksByAuthorCreated(authorId: "1") {
     *         id
     *         title
     *     }
     * }
     */
    @SubscriptionMapping
    public Flux<Book> booksByAuthorCreated(@Argument Long authorId) {
        return bookEventPublisher.getBooksByAuthorCreatedStream(authorId);
    }
}
