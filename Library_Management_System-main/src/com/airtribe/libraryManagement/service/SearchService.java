package com.airtribe.libraryManagement.service;

import com.airtribe.libraryManagement.entity.Book;
import com.airtribe.libraryManagement.repo.BookRepository;

import java.util.List;
import java.util.Optional;

public class SearchService {
    private final BookRepository bookRepository;

    public SearchService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public Optional<Book> findByIsbn(String isbn) {
        return bookRepository.findByIsbn(isbn);
    }

    public List<Book> findByTitle(String title) {
        return bookRepository.findByTitle(title);
    }

    public List<Book> findByAuthor(String author) {
        return bookRepository.findByAuthor(author);
    }
}
