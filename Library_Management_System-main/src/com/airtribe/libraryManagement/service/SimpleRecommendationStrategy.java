package com.airtribe.libraryManagement.service;

import com.airtribe.libraryManagement.entity.Book;
import com.airtribe.libraryManagement.repo.BookRepository;
import com.airtribe.libraryManagement.repo.PatronRepository;

import java.util.*;
import java.util.stream.Collectors;

public class SimpleRecommendationStrategy implements RecommendationStrategy {
    private final PatronRepository patronRepository;
    private final BookRepository bookRepository;

    public SimpleRecommendationStrategy(PatronRepository patronRepository, BookRepository bookRepository) {
        this.patronRepository = patronRepository;
        this.bookRepository = bookRepository;
    }

    @Override
    public List<Book> recommend(String patronId, Collection<Book> inventory) {
        var patronOpt = patronRepository.findById(patronId);
        if (patronOpt.isEmpty())
            return Collections.emptyList();

        var patron = patronOpt.get();
        // Simple heuristic: count most-borrowed authors from history
        Map<String, Long> authorCount = patron.getBorrowHistory().stream()
                .map(isbn -> bookRepository.findByIsbn(isbn))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .map(Book::getAuthor)
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(a -> a, Collectors.counting()));

        List<String> favoriteAuthors = authorCount.entrySet().stream()
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        // Recommend books from favorite authors that the patron hasn't borrowed yet
        List<Book> candidates = inventory.stream()
                .filter(Book::isAvailable)
                .filter(b -> !patron.getBorrowHistory().contains(b.getIsbn()))
                .collect(Collectors.toList());

        // order by author preference
        candidates.sort(Comparator.comparingInt(b -> {
            int idx = favoriteAuthors.indexOf(b.getAuthor());
            return idx < 0 ? Integer.MAX_VALUE : idx;
        }));

        return candidates.stream().limit(10).collect(Collectors.toList());
    }
}
