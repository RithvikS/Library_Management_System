# Library Management System Documentation

This documentation is a companion to the Library Management System Java project.

## Overview

The system manages books, patrons, lending, reservations, and multi-branch operations.
It uses OOP principles, SOLID design, and common design patterns.

## Features

- Book management: add, update, search, and manage availability
- Patron management: register patrons and track borrowing history
- Lending process: checkout and return books
- Inventory tracking: available vs borrowed books
- Reservation system: queue reservations for checked-out books
- Multi-branch support: branch-specific book assignment and transfers
- Recommendation system: author-based suggestions using borrow history

## Project Structure

- `src/com/airtribe/libraryManagement/` - main application and service packages
- `src/com/airtribe/libraryManagement/entity/` - domain model classes
- `src/com/airtribe/libraryManagement/repo/` - repository interfaces and in-memory implementations
- `src/com/airtribe/libraryManagement/service/` - business logic services
- `src/com/airtribe/libraryManagement/factory/` - repository factory
- `src/com/airtribe/libraryManagement/util/` - utilities like notification service

## Running the Project

1. Compile the project:
   ```bash
   javac -d out -sourcepath src src/com/airtribe/libraryManagement/App.java
   ```
2. Run the application:
   ```bash
   java -cp out com.airtribe.libraryManagement.App
   ```

## Notes

- This project does not use a database; it relies on in-memory storage.
- The `App` class uses `Scanner` to allow user-driven operation selection.
- Logging is handled through `java.util.logging`.
