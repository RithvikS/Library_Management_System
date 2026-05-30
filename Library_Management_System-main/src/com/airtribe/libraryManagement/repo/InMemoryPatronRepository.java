package com.airtribe.libraryManagement.repo;

import com.airtribe.libraryManagement.entity.Patron;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryPatronRepository implements PatronRepository {
    private final Map<String, Patron> storage = new ConcurrentHashMap<>();

    @Override
    public void add(Patron patron) {
        storage.put(patron.getId(), patron);
    }

    @Override
    public void update(Patron patron) {
        storage.put(patron.getId(), patron);
    }

    @Override
    public void remove(String patronId) {
        storage.remove(patronId);
    }

    @Override
    public Optional<Patron> findById(String patronId) {
        return Optional.ofNullable(storage.get(patronId));
    }

    @Override
    public List<Patron> listAll() {
        return new ArrayList<>(storage.values());
    }
}
