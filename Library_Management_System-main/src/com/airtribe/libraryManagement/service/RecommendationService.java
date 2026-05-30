package com.airtribe.libraryManagement.service;

import com.airtribe.libraryManagement.entity.Book;
import com.airtribe.libraryManagement.repo.BookRepository;

import java.util.Collection;
import java.util.List;

public class RecommendationService {
    private final RecommendationStrategy strategy;
    private final BookRepository bookRepository;

    public RecommendationService(RecommendationStrategy strategy, BookRepository bookRepository) {
        this.strategy = strategy;
        this.bookRepository = bookRepository;
    }

    public List<Book> recommendFor(String patronId) {
        Collection<Book> inventory = bookRepository.listAll();
        return strategy.recommend(patronId, inventory);
    }
}
