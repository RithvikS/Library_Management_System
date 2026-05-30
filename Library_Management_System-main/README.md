# Library Management System

A comprehensive Java-based Library Management System demonstrating Object-Oriented Programming (OOP), SOLID principles, and relevant design patterns.

## Overview

This system helps librarians efficiently manage books, patrons, and lending processes across multiple library branches. It includes advanced features such as book reservations, multi-branch support, and intelligent book recommendations.

## Key Features

### Core Functionality

- ✅ **Book Management**: Add, remove, update, and search books by title, author, or ISBN
- ✅ **Patron Management**: Register library members and track their borrowing history
- ✅ **Lending Process**: Checkout and return books with proper state management
- ✅ **Inventory Management**: Track available and borrowed books in real-time

### Advanced Features

- ✅ **Multi-branch Support**: Manage books across multiple library locations
- ✅ **Book Transfers**: Transfer books between branches (when available)
- ✅ **Reservation System**: Reserve books that are currently checked out with FIFO queue
- ✅ **Notifications**: Notify patrons when reserved books become available
- ✅ **Recommendations**: Smart book recommendations based on borrowing history and author preferences

## Architecture & Design Patterns

### Design Patterns Implemented

1. **Factory Pattern**
   - `RepositoryFactory`: Creates appropriate repository implementations
   - Decouples object creation from usage
   - Allows easy switching between in-memory and persistent storage

2. **Strategy Pattern**
   - `RecommendationStrategy`: Interface for different recommendation algorithms
   - `SimpleRecommendationStrategy`: Implementation based on author preferences
   - Enables pluggable recommendation algorithms

3. **Observer Pattern**
   - `NotificationService`: Notifies patrons when reserved books become available
   - Decouples reservation system from notification logic

### SOLID Principles Applied

- **Single Responsibility**: Each class has one reason to change
  - `LendingService` handles only checkout/return logic
  - `SearchService` handles only book searches
  - `BranchService` handles only branch operations

- **Open/Closed Principle**: Open for extension, closed for modification
  - `RecommendationStrategy` allows new algorithms without modifying existing code

- **Liskov Substitution**: Implementations can replace interfaces
  - Both `InMemoryBookRepository` and `InMemoryPatronRepository` properly implement their interfaces

- **Interface Segregation**: Specific interfaces for specific needs
  - `BookRepository` and `PatronRepository` segregated instead of one large interface

- **Dependency Inversion**: Depend on abstractions, not concretions
  - Services depend on repository interfaces, not concrete implementations

## Class Diagram

```
┌─────────────────────────────────────────────────────────────────────────┐
│                        ENTITY LAYER                                      │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                           │
│  ┌──────────────┐     ┌──────────────┐     ┌──────────────┐            │
│  │    Book      │     │   Patron     │     │   Branch     │            │
│  ├──────────────┤     ├──────────────┤     ├──────────────┤            │
│  │ -isbn        │     │ -id          │     │ -id          │            │
│  │ -title       │     │ -name        │     │ -name        │            │
│  │ -author      │     │ -email       │     └──────────────┘            │
│  │ -year        │     │ -history     │                                  │
│  │ -available   │     │ -reserved    │                                  │
│  │ -branchId    │     └──────────────┘                                  │
│  └──────────────┘                                                        │
└─────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│                   REPOSITORY LAYER (Data Access)                        │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                           │
│  ┌─────────────────────────┐  ┌─────────────────────────┐              │
│  │ BookRepository (I)      │  │ PatronRepository (I)    │              │
│  │ <<interface>>           │  │ <<interface>>           │              │
│  ├─────────────────────────┤  ├─────────────────────────┤              │
│  │ +add()                  │  │ +add()                  │              │
│  │ +remove()               │  │ +remove()               │              │
│  │ +update()               │  │ +update()               │              │
│  │ +findByIsbn()           │  │ +findById()             │              │
│  │ +findByTitle()          │  │ +listAll()              │              │
│  │ +findByAuthor()         │  └─────────────────────────┘              │
│  │ +listAll()              │                                             │
│  └──────────────┬──────────┘                                             │
│                 │                                                        │
│    ┌────────────┴────────────┐                                          │
│    │                         │                                          │
│    v                         v                                          │
│ ┌──────────────────┐  ┌──────────────────────┐                        │
│ │InMemoryBookRepo  │  │InMemoryPatronRepo    │                        │
│ └──────────────────┘  └──────────────────────┘                        │
│                                                                           │
└─────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│                      SERVICE LAYER (Business Logic)                     │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                           │
│  ┌──────────────────────┐  ┌──────────────────────┐                   │
│  │  LendingService      │  │  SearchService       │                   │
│  ├──────────────────────┤  ├──────────────────────┤                   │
│  │ +checkout()          │  │ +findByIsbn()        │                   │
│  │ +returnBook()        │  │ +findByTitle()       │                   │
│  └──────────────────────┘  │ +findByAuthor()      │                   │
│                             └──────────────────────┘                   │
│  ┌──────────────────────┐  ┌──────────────────────┐                   │
│  │ReservationService    │  │  BranchService       │                   │
│  ├──────────────────────┤  ├──────────────────────┤                   │
│  │ +reserve()           │  │ +transferBook()      │                   │
│  │ +popNextPatron()     │  │ +getBooksInBranch()  │                   │
│  │ +cancelReservation() │  │ +searchByAuthor...() │                   │
│  │ +hasReservations()   │  └──────────────────────┘                   │
│  └──────────────────────┘                                              │
│  ┌──────────────────────────────────────────────┐                     │
│  │   RecommendationService                      │                     │
│  ├──────────────────────────────────────────────┤                     │
│  │ -strategy: RecommendationStrategy            │                     │
│  │ +recommendFor(patronId): List<Book>          │                     │
│  └──────────────────────────────────────────────┘                     │
│           │ delegates to                                               │
│           v                                                            │
│  ┌──────────────────────────────┐                                    │
│  │ RecommendationStrategy (I)   │                                    │
│  ├──────────────────────────────┤                                    │
│  │ +recommend(...): List<Book>  │                                    │
│  └──────────────────────────────┘                                    │
│           ^                                                            │
│           │ implements                                                │
│           │                                                            │
│  ┌────────┴──────────────┐                                           │
│  │SimpleRecommendation   │                                           │
│  │Strategy               │                                           │
│  └───────────────────────┘                                           │
│                                                                           │
└─────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│                        UTILITY & FACTORY                                │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                           │
│  ┌──────────────────────┐  ┌──────────────────────┐                   │
│  │RepositoryFactory    │  │ NotificationService  │                   │
│  ├──────────────────────┤  ├──────────────────────┤                   │
│  │ +createBook...()     │  │ +notifyPatron...()   │                   │
│  │ +createPatron...()   │  └──────────────────────┘                   │
│  └──────────────────────┘                                              │
│                                                                           │
└─────────────────────────────────────────────────────────────────────────┘
```

## Project Structure

```
src/com/airtribe/libraryManagement/
├── App.java                           # Main entry point with demo scenarios
├── entity/                            # Domain models
│   ├── Book.java                      # Book entity with ISBN, title, author, availability
│   ├── Patron.java                    # Patron entity with borrowing history
│   └── Branch.java                    # Branch entity for multi-branch support
├── repo/                              # Data access layer (Repository pattern)
│   ├── BookRepository.java            # Interface for book data operations
│   ├── InMemoryBookRepository.java    # In-memory implementation
│   ├── PatronRepository.java          # Interface for patron data operations
│   └── InMemoryPatronRepository.java  # In-memory implementation
├── service/                           # Business logic layer
│   ├── LendingService.java            # Handles checkout/return with reservation checks
│   ├── SearchService.java             # Search functionality (title, author, ISBN)
│   ├── ReservationService.java        # Queue-based reservation management
│   ├── BranchService.java             # Multi-branch operations and transfers
│   ├── RecommendationService.java     # Book recommendations (Strategy pattern)
│   ├── RecommendationStrategy.java    # Strategy interface for recommendations
│   └── SimpleRecommendationStrategy.java # Recommendation algorithm based on author history
├── factory/                           # Factory pattern
│   └── RepositoryFactory.java         # Creates repository instances
└── util/                              # Utility classes
    └── NotificationService.java       # Notification system for reservations
```

## Setup & Running

### Prerequisites

- Java 11 or higher
- Maven (optional, for building)

### Compilation

```bash
# Navigate to project directory
cd "Java Project1"

# Compile using javac (all classes)
javac -d out src/com/airtribe/libraryManagement/**/*.java

# Or compile the main App class
javac -d out -sourcepath src src/com/airtribe/libraryManagement/App.java
```

### Running

```bash
# Navigate to output directory
cd out

# Run the application
java com.airtribe.libraryManagement.App
```

### Expected Output

The application will demonstrate:

1. Book addition to different branches
2. Patron registration
3. Checkout and return operations
4. Reservation queue management
5. Book search functionality
6. Recommendation engine
7. Multi-branch operations including book transfers

## Key Classes & Responsibilities

### Entity Classes

| Class    | Responsibility                                                                                         |
| -------- | ------------------------------------------------------------------------------------------------------ |
| `Book`   | Represents a book with ISBN, title, author, publication year, availability status, and branch location |
| `Patron` | Represents a library member with borrowing history and reservations                                    |
| `Branch` | Represents a library branch location                                                                   |

### Repository Classes

| Class                      | Responsibility                                           |
| -------------------------- | -------------------------------------------------------- |
| `BookRepository`           | Interface defining CRUD operations for books             |
| `InMemoryBookRepository`   | In-memory storage implementation using ConcurrentHashMap |
| `PatronRepository`         | Interface defining CRUD operations for patrons           |
| `InMemoryPatronRepository` | In-memory storage implementation using ConcurrentHashMap |

### Service Classes

| Class                          | Responsibility                                                        |
| ------------------------------ | --------------------------------------------------------------------- |
| `LendingService`               | Manages checkout/return with reservation validation and notifications |
| `SearchService`                | Provides search functionality by ISBN, title, or author               |
| `ReservationService`           | Maintains FIFO queue of book reservations                             |
| `BranchService`                | Handles multi-branch operations and inter-branch transfers            |
| `RecommendationService`        | Generates personalized recommendations using strategy pattern         |
| `SimpleRecommendationStrategy` | Recommends books based on patron's favorite authors                   |

### Utility Classes

| Class                 | Responsibility                                           |
| --------------------- | -------------------------------------------------------- |
| `RepositoryFactory`   | Creates appropriate repository implementations           |
| `NotificationService` | Sends notifications when reserved books become available |

## Core Business Logic

### Book Checkout Flow

1. Verify book exists and is available
2. Check if book has reservations
3. If reserved, verify patron has reservation
4. Mark book as unavailable
5. Add ISBN to patron's borrowing history
6. Log the transaction

### Book Return Flow

1. Verify book exists
2. Mark book as available
3. Pop next patron from reservation queue (if any)
4. Notify next patron that reserved book is available
5. Log the transaction

### Reservation System

- Uses FIFO queue (ArrayDeque) for fairness
- Only patron with active reservation can checkout reserved book
- Automatic notification when book becomes available
- Thread-safe using synchronized methods

### Recommendation Algorithm

1. Analyze patron's borrowing history
2. Group books by author and count occurrences
3. Rank authors by frequency (most-borrowed first)
4. Recommend available books from top authors that patron hasn't borrowed
5. Limit to top 10 recommendations

### Multi-branch Transfer

1. Verify book exists
2. Verify book is in source branch
3. Verify book is available (not checked out/reserved)
4. Update book's branch ID
5. Persist and log transfer

## Thread Safety

- **ConcurrentHashMap**: Used in repositories for thread-safe concurrent access
- **Synchronized Methods**: Used in ReservationService for atomic operations on reservation queues
- **Immutable Fields**: ISBN in Book and ID in Patron are final (immutable)

## Extensibility Points

### Adding New Recommendation Algorithms

```java
public class AdvancedRecommendationStrategy implements RecommendationStrategy {
    @Override
    public List<Book> recommend(String patronId, Collection<Book> inventory) {
        // Implementation
    }
}

// Use with dependency injection
RecommendationStrategy advanced = new AdvancedRecommendationStrategy(...);
RecommendationService service = new RecommendationService(advanced, bookRepo);
```

### Switching to Database Storage

```java
public class RepositoryFactory {
    public static BookRepository createBookRepository() {
        // return new DatabaseBookRepository(); // Switch to DB
        return new InMemoryBookRepository(); // In-memory
    }
}
```

## Logging

The system uses Java's built-in `java.util.logging` framework. All important operations are logged:

- Checkout/return operations
- Reservations and cancellations
- Book transfers
- Search queries
- Recommendations
- Errors and warnings

## Future Enhancements

1. **Database Persistence**: Replace in-memory storage with JDBC/JPA
2. **User Authentication**: Add patron login system
3. **Late Fees**: Implement due dates and fine calculations
4. **Email Notifications**: Real email integration instead of logging
5. **Rating & Reviews**: Allow patrons to review books
6. **Extended Analytics**: Track borrowing trends, popular books
7. **REST API**: Expose functionality via REST endpoints
8. **Web Interface**: Build a web UI for patrons and librarians

## Dependencies

- **Java Standard Library**: `java.util`, `java.util.logging`, `java.util.concurrent`
- **No external dependencies**: This is a pure Java project with no external libraries

## License

This project is for educational purposes.

## Author

A demonstration of Object-Oriented Programming and SOLID principles in Java.
