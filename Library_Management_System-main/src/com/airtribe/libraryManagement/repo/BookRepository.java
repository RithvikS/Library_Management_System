package com.airtribe.libraryManagement.repo;

import com.airtribe.libraryManagement.entity.Book;

import java.util.List;
import java.util.Optional;

public interface BookRepository {
    void add(Book book);

    void remove(String isbn);

    void update(Book book);

    Optional<Book> findByIsbn(String isbn);

    List<Book> findByTitle(String title);

    List<Book> findByAuthor(String author);

    List<Book> listAll();
}
