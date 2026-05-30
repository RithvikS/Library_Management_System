package com.airtribe.libraryManagement.service;

import com.airtribe.libraryManagement.entity.Book;

import java.util.Collection;
import java.util.List;

public interface RecommendationStrategy {
    List<Book> recommend(String patronId, Collection<Book> inventory);
}
