package com.airtribe.libraryManagement.repo;

import com.airtribe.libraryManagement.entity.Book;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryBookRepository implements BookRepository {
    private final Map<String, Book> storage = new ConcurrentHashMap<>();

    @Override
    public void add(Book book) {
        storage.put(book.getIsbn(), book);
    }

    @Override
    public void remove(String isbn) {
        storage.remove(isbn);
    }

    @Override
    public void update(Book book) {
        storage.put(book.getIsbn(), book);
    }

    @Override
    public Optional<Book> findByIsbn(String isbn) {
        return Optional.ofNullable(storage.get(isbn));
    }

    @Override
    public List<Book> findByTitle(String title) {
        if (title == null)
            return new ArrayList<>();
        String q = title.toLowerCase();
        return storage.values().stream()
                .filter(b -> b.getTitle() != null && b.getTitle().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }

    @Override
    public List<Book> findByAuthor(String author) {
        if (author == null)
            return new ArrayList<>();
        String q = author.toLowerCase();
        return storage.values().stream()
                .filter(b -> b.getAuthor() != null && b.getAuthor().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }

    @Override
    public List<Book> listAll() {
        return new ArrayList<>(storage.values());
    }
}
