# Spring Boot GraphQL Demo

A Spring Boot application demonstrating GraphQL API implementation with JPA and H2 database.

## Tech Stack

- **Spring Boot 3.2.1**
- **Spring GraphQL**
- **Spring Data JPA**
- **H2 Database** (in-memory)
- **Lombok**
- **Java 21**

## Project Structure

```
src/main/java/com/example/graphqldemo/
├── GraphqlDemoApplication.java    # Main application class
├── config/
│   └── DataInitializer.java       # Sample data loader
├── controller/
│   ├── AuthorController.java      # GraphQL resolvers for Author
│   └── BookController.java        # GraphQL resolvers for Book
├── dto/
│   ├── AuthorInput.java           # Input DTO for Author mutations
│   └── BookInput.java             # Input DTO for Book mutations
├── entity/
│   ├── Author.java                # Author JPA entity
│   └── Book.java                  # Book JPA entity
└── repository/
    ├── AuthorRepository.java      # Author JPA repository
    └── BookRepository.java        # Book JPA repository

src/main/resources/
├── application.properties         # Application configuration
└── graphql/
    └── schema.graphqls            # GraphQL schema definition
```

## Running the Application

### Prerequisites
- Java 21 or higher
- Maven 3.6+

### Build and Run

```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## GraphQL Endpoints

- **GraphQL Endpoint**: `http://localhost:8080/graphql`
- **GraphiQL Interface**: `http://localhost:8080/graphiql`
- **H2 Console**: `http://localhost:8080/h2-console`

## Sample GraphQL Queries

### Query All Books
```graphql
query {
  allBooks {
    id
    title
    isbn
    pageCount
    publishedYear
    author {
      id
      firstName
      lastName
    }
  }
}
```

### Query Book by ID
```graphql
query {
  bookById(id: 1) {
    id
    title
    author {
      firstName
      lastName
    }
  }
}
```

### Query All Authors
```graphql
query {
  allAuthors {
    id
    firstName
    lastName
    email
    books {
      id
      title
    }
  }
}
```

### Query Author by ID
```graphql
query {
  authorById(id: 1) {
    id
    firstName
    lastName
    books {
      title
      publishedYear
    }
  }
}
```

## Sample GraphQL Mutations

### Create Author
```graphql
mutation {
  createAuthor(input: {
    firstName: "Mark"
    lastName: "Twain"
    email: "mark.twain@example.com"
  }) {
    id
    firstName
    lastName
    email
  }
}
```

### Create Book
```graphql
mutation {
  createBook(input: {
    title: "The Adventures of Tom Sawyer"
    isbn: "978-0486400778"
    pageCount: 224
    publishedYear: 1876
    authorId: 4
  }) {
    id
    title
    isbn
    author {
      firstName
      lastName
    }
  }
}
```

### Update Book
```graphql
mutation {
  updateBook(id: 1, input: {
    title: "1984 - Updated Edition"
    isbn: "978-0451524935"
    pageCount: 350
    publishedYear: 1949
    authorId: 1
  }) {
    id
    title
    pageCount
  }
}
```

### Delete Book
```graphql
mutation {
  deleteBook(id: 1)
}
```

### Update Author
```graphql
mutation {
  updateAuthor(id: 1, input: {
    firstName: "George"
    lastName: "Orwell"
    email: "george.orwell@newmail.com"
  }) {
    id
    firstName
    lastName
    email
  }
}
```

### Delete Author
```graphql
mutation {
  deleteAuthor(id: 1)
}
```

## H2 Database Console

Access the H2 console at `http://localhost:8080/h2-console` with these settings:

- **JDBC URL**: `jdbc:h2:mem:graphqldb`
- **Username**: `sa`
- **Password**: (leave empty)

## Sample Data

The application comes pre-loaded with sample data:

### Authors
1. George Orwell
2. Jane Austen
3. Ernest Hemingway

### Books
1. 1984 (George Orwell)
2. Animal Farm (George Orwell)
3. Pride and Prejudice (Jane Austen)
4. Sense and Sensibility (Jane Austen)
5. The Old Man and the Sea (Ernest Hemingway)

