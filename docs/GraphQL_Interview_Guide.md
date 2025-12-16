# 🎯 Complete GraphQL Interview Guide

> Comprehensive preparation guide for GraphQL interviews  
> Last Updated: December 2024

---

## 📑 Table of Contents

1. [What is GraphQL?](#1-what-is-graphql)
2. [GraphQL vs REST](#2-graphql-vs-rest)
3. [Core Concepts](#3-core-concepts)
4. [Schema & Types](#4-schema--types)
5. [Queries](#5-queries)
6. [Mutations](#6-mutations)
7. [Subscriptions](#7-subscriptions)
8. [Resolvers](#8-resolvers)
9. [N+1 Problem](#9-n1-problem)
10. [Directives](#10-directives)
11. [Error Handling](#11-error-handling)
12. [Security](#12-security)
13. [Spring GraphQL](#13-spring-graphql)
14. [Apollo & DataLoader](#14-apollo--dataloader)
15. [Federation](#15-federation)
16. [Best Practices](#16-best-practices)
17. [Scenario Questions](#17-scenario-questions)
18. [Quick Cheatsheet](#18-quick-cheatsheet)

---

## 1. What is GraphQL?

### Definition
GraphQL is a **query language for APIs** and a **runtime** for executing those queries with your existing data.

### Key Characteristics
- Developed by Facebook in 2012, open-sourced in 2015
- Single endpoint (typically `/graphql`)
- Strongly typed schema
- Client specifies exactly what data it needs
- Hierarchical structure mirrors the response

### Interview Answer
> *"GraphQL is a query language and runtime for APIs that allows clients to request exactly the data they need. Unlike REST with multiple endpoints returning fixed structures, GraphQL provides a single endpoint where clients define the shape of the response through queries. It's strongly typed with a schema that serves as a contract between client and server."*

---

## 2. GraphQL vs REST

### Comparison Table

| Aspect | REST | GraphQL |
|--------|------|---------|
| **Endpoints** | Multiple (`/users`, `/posts`) | Single (`/graphql`) |
| **Data Fetching** | Fixed response per endpoint | Client specifies fields |
| **Over-fetching** | Common (get unnecessary data) | Eliminated |
| **Under-fetching** | Common (multiple requests needed) | Single request |
| **Versioning** | URL versioning (`/v1/`, `/v2/`) | No versioning needed |
| **Type System** | Optional (OpenAPI/Swagger) | Mandatory (Schema) |
| **Caching** | HTTP caching (easy) | Custom caching (complex) |
| **File Upload** | Native support | Requires workarounds |
| **Learning Curve** | Lower | Higher |
| **Tooling** | Mature | Growing rapidly |

### Over-fetching Example
```
REST: GET /users/1
Returns: { id, name, email, phone, address, bio, avatar, settings, ... }
Needed: Just name and email ❌

GraphQL: 
query { user(id: 1) { name email } }
Returns: { name, email } ✅
```

### Under-fetching Example
```
REST (3 requests):
1. GET /users/1
2. GET /users/1/posts
3. GET /posts/1/comments

GraphQL (1 request):
query {
    user(id: 1) {
        name
        posts {
            title
            comments { text }
        }
    }
}
```

---

## 3. Core Concepts

### Three Operation Types

| Operation | Purpose | HTTP Equivalent | Connection |
|-----------|---------|-----------------|------------|
| **Query** | Read data | GET | HTTP |
| **Mutation** | Write data (Create/Update/Delete) | POST, PUT, DELETE | HTTP |
| **Subscription** | Real-time updates | WebSocket | WebSocket |

### Schema Definition Language (SDL)
The language used to define GraphQL schemas.

```graphql
# Type definition
type Book {
    id: ID!
    title: String!
    author: Author
}

# Query definition
type Query {
    books: [Book]
}

# Mutation definition
type Mutation {
    createBook(title: String!): Book
}
```

### Resolver
A function that returns data for a field in the schema.

---

## 4. Schema & Types

### Scalar Types (Built-in)

| Type | Description | Example |
|------|-------------|---------|
| `ID` | Unique identifier (serialized as String) | `"123"` |
| `String` | UTF-8 text | `"Hello"` |
| `Int` | 32-bit signed integer | `42` |
| `Float` | Double-precision floating point | `3.14` |
| `Boolean` | True or false | `true` |

### Type Modifiers

| Syntax | Meaning | Example |
|--------|---------|---------|
| `Type` | Nullable | `author: Author` (can be null) |
| `Type!` | Non-nullable | `title: String!` (never null) |
| `[Type]` | List (nullable) | `[Book]` (list can be null, items can be null) |
| `[Type!]` | List of non-null | `[Book!]` (items never null, list can be null) |
| `[Type]!` | Non-null list | `[Book]!` (list never null, items can be null) |
| `[Type!]!` | Non-null list of non-null | `[Book!]!` (strictest) |

### Object Types
```graphql
type Book {
    id: ID!
    title: String!
    pageCount: Int
    author: Author      # Relationship
    tags: [String]      # List of scalars
}
```

### Input Types
Used only for arguments in mutations/queries.

```graphql
input BookInput {
    title: String!
    isbn: String
    authorId: ID
}

type Mutation {
    createBook(input: BookInput!): Book
}
```

### Enum Types
```graphql
enum OrderStatus {
    PENDING
    PROCESSING
    SHIPPED
    DELIVERED
    CANCELLED
}

type Order {
    status: OrderStatus!
}
```

### Interface Types
```graphql
interface Node {
    id: ID!
}

type Book implements Node {
    id: ID!
    title: String!
}

type Author implements Node {
    id: ID!
    name: String!
}
```

### Union Types
```graphql
union SearchResult = Book | Author | Publisher

type Query {
    search(term: String!): [SearchResult]
}
```

---

## 5. Queries

### Basic Query
```graphql
query {
    books {
        id
        title
    }
}
```

### Query with Arguments
```graphql
query {
    book(id: "1") {
        title
        author {
            name
        }
    }
}
```

### Named Query with Variables
```graphql
query GetBook($bookId: ID!) {
    book(id: $bookId) {
        title
        author {
            name
        }
    }
}

# Variables (sent separately):
{
    "bookId": "1"
}
```

### Aliases
```graphql
query {
    firstBook: book(id: "1") { title }
    secondBook: book(id: "2") { title }
}
```

### Fragments
```graphql
fragment BookDetails on Book {
    id
    title
    isbn
    pageCount
}

query {
    book(id: "1") {
        ...BookDetails
        author { name }
    }
}
```

---

## 6. Mutations

### Basic Mutation
```graphql
mutation {
    createBook(input: {
        title: "New Book"
        isbn: "123-456"
    }) {
        id
        title
    }
}
```

### Mutation with Variables
```graphql
mutation CreateBook($input: BookInput!) {
    createBook(input: $input) {
        id
        title
        author {
            name
        }
    }
}

# Variables:
{
    "input": {
        "title": "GraphQL Guide",
        "isbn": "978-123",
        "authorId": "1"
    }
}
```

### Multiple Mutations
```graphql
mutation {
    createAuthor(input: { name: "John" }) {
        id
    }
    createBook(input: { title: "Book", authorId: "1" }) {
        id
    }
}
```

---

## 7. Subscriptions

### Concept
Subscriptions provide real-time data using WebSocket connections. The server pushes data to clients when events occur.

### Schema Definition
```graphql
type Subscription {
    bookCreated: Book
    bookUpdated: Book
    bookDeleted: ID
    orderStatusChanged(orderId: ID!): Order
}
```

### Client Subscription
```graphql
subscription {
    bookCreated {
        id
        title
        author {
            name
        }
    }
}
```

### Flow Diagram
```
┌────────┐                              ┌────────┐
│ Client │ ──── WebSocket Connect ────► │ Server │
│        │                              │        │
│        │ ◄─── Connection Ack ──────── │        │
│        │                              │        │
│        │ ──── Subscribe ────────────► │        │
│        │                              │        │
│        │ ◄─── Event 1 ─────────────── │        │
│        │ ◄─── Event 2 ─────────────── │        │
│        │ ◄─── Event N ─────────────── │        │
│        │                              │        │
│        │ ──── Unsubscribe ──────────► │        │
└────────┘                              └────────┘
```

### WebSocket Protocol Messages
```json
// 1. Connection Init
{"type": "connection_init", "payload": {}}

// 2. Subscribe
{
    "id": "1",
    "type": "subscribe",
    "payload": {
        "query": "subscription { bookCreated { id title } }"
    }
}

// 3. Receive Data
{
    "id": "1",
    "type": "next",
    "payload": {
        "data": {
            "bookCreated": { "id": "1", "title": "New Book" }
        }
    }
}

// 4. Unsubscribe
{"id": "1", "type": "complete"}
```

---

## 8. Resolvers

### What are Resolvers?
Functions that return data for each field in the schema. They can fetch from databases, APIs, or any data source.

### Resolver Arguments

| Argument | Description |
|----------|-------------|
| `parent` / `root` | Result from parent resolver |
| `args` | Arguments passed to the field |
| `context` | Shared data (auth, dataloaders, etc.) |
| `info` | Query AST and schema info |

### JavaScript/Apollo Example
```javascript
const resolvers = {
    Query: {
        books: (parent, args, context, info) => {
            return context.db.books.findAll();
        },
        book: (parent, { id }, context) => {
            return context.db.books.findById(id);
        }
    },
    Book: {
        author: (book, args, context) => {
            return context.db.authors.findById(book.authorId);
        }
    },
    Mutation: {
        createBook: (parent, { input }, context) => {
            return context.db.books.create(input);
        }
    }
};
```

### Spring GraphQL Example
```java
@Controller
public class BookController {
    
    @QueryMapping
    public List<Book> books() {
        return bookRepository.findAll();
    }
    
    @QueryMapping
    public Book book(@Argument Long id) {
        return bookRepository.findById(id).orElse(null);
    }
    
    @SchemaMapping(typeName = "Book", field = "author")
    public Author author(Book book) {
        return authorRepository.findById(book.getAuthorId());
    }
    
    @MutationMapping
    public Book createBook(@Argument BookInput input) {
        return bookRepository.save(new Book(input));
    }
}
```

---

## 9. N+1 Problem

### What is it?
When fetching a list of N items with related data, naive implementation results in N+1 database queries.

### Example (Bad)
```graphql
query {
    books {          # 1 query: SELECT * FROM books (returns 10 books)
        title
        author {     # 10 queries: SELECT * FROM authors WHERE id = ?
            name
        }
    }
}
# Total: 11 queries ❌
```

### SQL Executed
```sql
SELECT * FROM books;                    -- Returns 10 books
SELECT * FROM authors WHERE id = 1;     -- For book 1
SELECT * FROM authors WHERE id = 2;     -- For book 2
SELECT * FROM authors WHERE id = 3;     -- For book 3
-- ... 7 more queries
```

### Solutions

#### 1. DataLoader (Node.js/Apollo)
```javascript
const authorLoader = new DataLoader(async (authorIds) => {
    const authors = await db.authors.findByIds(authorIds);
    return authorIds.map(id => authors.find(a => a.id === id));
});

// Resolver
const resolvers = {
    Book: {
        author: (book, args, { loaders }) => {
            return loaders.authorLoader.load(book.authorId);
        }
    }
};
```

#### 2. @BatchMapping (Spring GraphQL)
```java
@BatchMapping(typeName = "Book", field = "author")
public Map<Book, Author> authors(List<Book> books) {
    // 1. Collect all author IDs
    List<Long> authorIds = books.stream()
            .map(Book::getAuthorId)
            .distinct()
            .collect(toList());
    
    // 2. Batch fetch: SELECT * FROM authors WHERE id IN (...)
    List<Author> authors = authorRepository.findAllByIdIn(authorIds);
    
    // 3. Create lookup map
    Map<Long, Author> authorMap = authors.stream()
            .collect(toMap(Author::getId, a -> a));
    
    // 4. Map books to authors
    return books.stream()
            .collect(toMap(b -> b, b -> authorMap.get(b.getAuthorId())));
}
```

#### 3. JPA Join Fetch
```java
@Query("SELECT b FROM Book b JOIN FETCH b.author")
List<Book> findAllWithAuthors();
```

### Result with Batching
```sql
SELECT * FROM books;
SELECT * FROM authors WHERE id IN (1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
# Total: 2 queries ✅
```

### @SchemaMapping vs @BatchMapping

| Aspect | @SchemaMapping | @BatchMapping |
|--------|----------------|---------------|
| Calls | N times (per item) | 1 time (all items) |
| Parameter | Single parent | List of parents |
| Returns | Single value | Map<Parent, Value> |
| N+1 | Causes it | Solves it |

---

## 10. Directives

### Built-in Directives

| Directive | Location | Purpose |
|-----------|----------|---------|
| `@include(if: Boolean!)` | Field | Include if true |
| `@skip(if: Boolean!)` | Field | Skip if true |
| `@deprecated(reason: String)` | Schema | Mark deprecated |
| `@specifiedBy(url: String!)` | Schema | Scalar specification |

### @include and @skip Examples
```graphql
query GetBooks($showAuthor: Boolean!, $hidePrice: Boolean!) {
    books {
        title
        author @include(if: $showAuthor) {
            name
        }
        price @skip(if: $hidePrice)
    }
}

# Variables:
{ "showAuthor": true, "hidePrice": false }
```

### @deprecated Example
```graphql
type Book {
    id: ID!
    title: String!
    isbn: String @deprecated(reason: "Use sku instead")
    sku: String!
}
```

### Custom Directives
```graphql
directive @auth(role: String!) on FIELD_DEFINITION
directive @uppercase on FIELD_DEFINITION
directive @rateLimit(limit: Int!) on FIELD_DEFINITION

type Query {
    adminData: String @auth(role: "ADMIN")
    userName: String @uppercase
    publicData: String @rateLimit(limit: 100)
}
```

---

## 11. Error Handling

### Error Response Format
```json
{
    "data": {
        "book": null
    },
    "errors": [
        {
            "message": "Book not found",
            "path": ["book"],
            "locations": [{ "line": 2, "column": 3 }],
            "extensions": {
                "code": "NOT_FOUND",
                "timestamp": "2024-01-01T00:00:00Z"
            }
        }
    ]
}
```

### Key Points
- HTTP status is always 200 (unlike REST)
- Errors and data can coexist
- Partial data is possible
- `extensions` for custom error info

### Error Types

| Type | Description |
|------|-------------|
| Syntax Error | Invalid query syntax |
| Validation Error | Query doesn't match schema |
| Resolver Error | Error during execution |

### Spring GraphQL Error Handling
```java
@Component
public class CustomExceptionResolver 
        implements DataFetcherExceptionResolver {
    
    @Override
    public Mono<List<GraphQLError>> resolveException(
            Throwable ex, 
            DataFetchingEnvironment env) {
        
        if (ex instanceof NotFoundException) {
            return Mono.just(List.of(
                GraphqlErrorBuilder.newError()
                    .message(ex.getMessage())
                    .errorType(ErrorType.NOT_FOUND)
                    .path(env.getExecutionStepInfo().getPath())
                    .build()
            ));
        }
        return Mono.empty();
    }
}
```

---

## 12. Security

### Common Security Concerns

| Concern | Risk | Solution |
|---------|------|----------|
| Query Depth | Deep nested queries exhaust resources | Limit max depth |
| Query Complexity | Expensive queries | Calculate & limit complexity |
| Introspection | Schema exposure | Disable in production |
| Batching Attack | Many queries at once | Rate limiting |
| Injection | SQL/NoSQL injection | Parameterized queries |
| Authorization | Unauthorized data access | Field-level auth |

### Query Depth Attack Example
```graphql
# Malicious deep query
query {
    author {
        books {
            author {
                books {
                    author {
                        books {
                            # ... goes on forever
                        }
                    }
                }
            }
        }
    }
}
```

### Solutions

#### Disable Introspection
```properties
# Spring Boot
spring.graphql.schema.introspection.enabled=false
```

#### Depth Limiting
```java
@Bean
public GraphQL graphQL(GraphQLSchema schema) {
    return GraphQL.newGraphQL(schema)
        .instrumentation(new MaxQueryDepthInstrumentation(5))
        .build();
}
```

#### Field-Level Authorization
```java
@SchemaMapping(typeName = "User", field = "email")
@PreAuthorize("hasRole('ADMIN') or #user.id == authentication.principal.id")
public String email(User user) {
    return user.getEmail();
}
```

---

## 13. Spring GraphQL

### Dependencies
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-graphql</artifactId>
</dependency>

<!-- For subscriptions -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-websocket</artifactId>
</dependency>
```

### Configuration
```properties
# GraphQL endpoint
spring.graphql.path=/graphql

# GraphiQL UI
spring.graphql.graphiql.enabled=true
spring.graphql.graphiql.path=/graphiql

# WebSocket for subscriptions
spring.graphql.websocket.path=/graphql

# Schema
spring.graphql.schema.printer.enabled=true
spring.graphql.schema.locations=classpath:graphql/
```

### Annotations

| Annotation | Purpose |
|------------|---------|
| `@QueryMapping` | Query resolver |
| `@MutationMapping` | Mutation resolver |
| `@SubscriptionMapping` | Subscription resolver |
| `@SchemaMapping` | Field resolver |
| `@BatchMapping` | Batch resolver (N+1 fix) |
| `@Argument` | Extract argument |

### Complete Controller Example
```java
@Controller
@RequiredArgsConstructor
public class BookController {

    private final BookRepository bookRepo;
    private final AuthorRepository authorRepo;
    private final BookEventPublisher publisher;

    // Queries
    @QueryMapping
    public List<Book> allBooks() {
        return bookRepo.findAll();
    }

    @QueryMapping
    public Book bookById(@Argument Long id) {
        return bookRepo.findById(id).orElse(null);
    }

    // Mutations
    @MutationMapping
    public Book createBook(@Argument BookInput input) {
        Book book = Book.builder()
                .title(input.getTitle())
                .isbn(input.getIsbn())
                .build();
        
        Book saved = bookRepo.save(book);
        publisher.publishBookCreated(saved);
        return saved;
    }

    // Batch Mapping (N+1 Solution)
    @BatchMapping(typeName = "Book", field = "author")
    public Map<Book, Author> authors(List<Book> books) {
        List<Long> ids = books.stream()
                .map(b -> b.getAuthorId())
                .collect(toList());
        
        Map<Long, Author> authorMap = authorRepo
                .findAllByIdIn(ids).stream()
                .collect(toMap(Author::getId, a -> a));
        
        return books.stream()
                .collect(toMap(b -> b, 
                    b -> authorMap.get(b.getAuthorId())));
    }
}
```

### Subscription Controller
```java
@Controller
@RequiredArgsConstructor
public class SubscriptionController {

    private final BookEventPublisher publisher;

    @SubscriptionMapping
    public Flux<Book> bookCreated() {
        return publisher.getBookCreatedStream();
    }
}
```

---

## 14. Apollo & DataLoader

### Apollo Server (Node.js)
```javascript
const { ApolloServer } = require('@apollo/server');

const server = new ApolloServer({
    typeDefs,
    resolvers,
    context: ({ req }) => ({
        user: getUser(req.headers.authorization),
        loaders: createLoaders()
    })
});
```

### DataLoader
Batches and caches database requests.

```javascript
const DataLoader = require('dataloader');

const createLoaders = () => ({
    authorLoader: new DataLoader(async (ids) => {
        const authors = await db.authors.findByIds(ids);
        // Must return in same order as ids
        return ids.map(id => 
            authors.find(a => a.id === id) || null
        );
    })
});

// Usage in resolver
const resolvers = {
    Book: {
        author: (book, args, { loaders }) => {
            return loaders.authorLoader.load(book.authorId);
        }
    }
};
```

### Apollo Client (React)
```javascript
import { useQuery, useMutation, gql } from '@apollo/client';

const GET_BOOKS = gql`
    query GetBooks {
        books {
            id
            title
        }
    }
`;

function BookList() {
    const { loading, error, data } = useQuery(GET_BOOKS);
    
    if (loading) return <p>Loading...</p>;
    if (error) return <p>Error: {error.message}</p>;
    
    return (
        <ul>
            {data.books.map(book => (
                <li key={book.id}>{book.title}</li>
            ))}
        </ul>
    );
}
```

---

## 15. Federation

### What is Federation?
Combining multiple GraphQL services into a single unified API.

### Architecture
```
┌─────────────────────────────────────────────┐
│              Apollo Gateway                  │
│         (Single GraphQL endpoint)           │
└─────────────────────────────────────────────┘
                    │
    ┌───────────────┼───────────────┐
    ▼               ▼               ▼
┌─────────┐   ┌─────────┐   ┌─────────┐
│  Users  │   │ Orders  │   │Products │
│ Service │   │ Service │   │ Service │
└─────────┘   └─────────┘   └─────────┘
```

### Key Concepts

| Concept | Description |
|---------|-------------|
| `@key` | Defines entity's unique identifier |
| `@extends` | Extends type from another service |
| `@external` | References external field |
| `@requires` | Fields needed from other services |
| `@provides` | Fields provided to other services |

### Example
```graphql
# Users Service
type User @key(fields: "id") {
    id: ID!
    name: String!
    email: String!
}

# Orders Service
type User @key(fields: "id") @extends {
    id: ID! @external
    orders: [Order]
}

type Order @key(fields: "id") {
    id: ID!
    user: User!
    total: Float!
}
```

---

## 16. Best Practices

### Schema Design
- ✅ Use meaningful, consistent naming
- ✅ Make fields nullable by default
- ✅ Use Input types for mutations
- ✅ Implement pagination for lists
- ✅ Version-less schema evolution

### Performance
- ✅ Use DataLoader/@BatchMapping for N+1
- ✅ Implement query complexity limits
- ✅ Use persisted queries
- ✅ Implement caching strategically

### Security
- ✅ Disable introspection in production
- ✅ Implement depth limiting
- ✅ Use field-level authorization
- ✅ Validate and sanitize inputs

### Error Handling
- ✅ Return meaningful error messages
- ✅ Use error extensions for codes
- ✅ Don't expose internal errors

---

## 17. Scenario Questions

### Q1: When would you choose GraphQL over REST?

**Choose GraphQL when:**
- Multiple clients with different data needs
- Complex, nested data relationships
- Rapid frontend iteration
- Real-time features needed
- Reducing network requests is critical

**Choose REST when:**
- Simple CRUD operations
- File uploads/downloads
- HTTP caching is critical
- Team unfamiliar with GraphQL

### Q2: Design a schema for a social media app

```graphql
type User {
    id: ID!
    username: String!
    email: String!
    posts: [Post]
    followers: [User]
    following: [User]
}

type Post {
    id: ID!
    content: String!
    author: User!
    likes: [User]
    comments: [Comment]
    createdAt: DateTime!
}

type Comment {
    id: ID!
    text: String!
    author: User!
    post: Post!
}

type Query {
    me: User
    user(id: ID!): User
    feed(limit: Int, offset: Int): [Post]
    post(id: ID!): Post
}

type Mutation {
    createPost(content: String!): Post
    likePost(postId: ID!): Post
    comment(postId: ID!, text: String!): Comment
    follow(userId: ID!): User
}

type Subscription {
    newPost: Post
    newComment(postId: ID!): Comment
}
```

### Q3: How would you implement pagination?

```graphql
# Offset-based
type Query {
    books(limit: Int = 10, offset: Int = 0): [Book]
}

# Cursor-based (recommended)
type Query {
    books(first: Int, after: String): BookConnection
}

type BookConnection {
    edges: [BookEdge]
    pageInfo: PageInfo!
}

type BookEdge {
    node: Book
    cursor: String!
}

type PageInfo {
    hasNextPage: Boolean!
    hasPreviousPage: Boolean!
    startCursor: String
    endCursor: String
}
```

---

## 18. Quick Cheatsheet

```
╔════════════════════════════════════════════════════════════════╗
║                     GRAPHQL CHEATSHEET                         ║
╠════════════════════════════════════════════════════════════════╣
║                                                                ║
║  OPERATIONS                                                    ║
║  ──────────                                                    ║
║  Query        → Read data (GET)                                ║
║  Mutation     → Write data (POST/PUT/DELETE)                   ║
║  Subscription → Real-time (WebSocket)                          ║
║                                                                ║
║  TYPE MODIFIERS                                                ║
║  ──────────────                                                ║
║  Type         → Nullable                                       ║
║  Type!        → Non-nullable (required)                        ║
║  [Type]       → List                                           ║
║  [Type!]!     → Non-null list of non-null items               ║
║                                                                ║
║  SCALAR TYPES                                                  ║
║  ────────────                                                  ║
║  ID, String, Int, Float, Boolean                               ║
║                                                                ║
║  DIRECTIVES                                                    ║
║  ──────────                                                    ║
║  @include(if:) → Include field if true                         ║
║  @skip(if:)    → Skip field if true                            ║
║  @deprecated   → Mark as deprecated                            ║
║                                                                ║
║  N+1 PROBLEM                                                   ║
║  ────────────                                                  ║
║  Problem  → N+1 database queries                               ║
║  Solution → DataLoader / @BatchMapping                         ║
║                                                                ║
║  SPRING ANNOTATIONS                                            ║
║  ──────────────────                                            ║
║  @QueryMapping        → Query resolver                         ║
║  @MutationMapping     → Mutation resolver                      ║
║  @SubscriptionMapping → Subscription resolver                  ║
║  @SchemaMapping       → Field resolver                         ║
║  @BatchMapping        → Batch resolver (N+1 fix)               ║
║  @Argument            → Get argument value                     ║
║                                                                ║
║  ENDPOINTS                                                     ║
║  ─────────                                                     ║
║  HTTP:      http://localhost:8080/graphql                     ║
║  WebSocket: ws://localhost:8080/graphql                       ║
║  GraphiQL:  http://localhost:8080/graphiql                    ║
║                                                                ║
║  POSTMAN BODY (HTTP POST)                                      ║
║  ────────────────────────                                      ║
║  {"query": "{ books { title } }"}                              ║
║                                                                ║
╚════════════════════════════════════════════════════════════════╝
```

---

## 📚 Additional Resources

- [GraphQL Official Docs](https://graphql.org/learn/)
- [Spring GraphQL Docs](https://docs.spring.io/spring-graphql/docs/current/reference/html/)
- [Apollo GraphQL](https://www.apollographql.com/docs/)
- [GraphQL Spec](https://spec.graphql.org/)
- [How to GraphQL](https://www.howtographql.com/)

---

> **Good luck with your interview!** 🚀🎯
