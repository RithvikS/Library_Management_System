package com.airtribe.libraryManagement.repo;

import com.airtribe.libraryManagement.entity.Patron;

import java.util.List;
import java.util.Optional;

public interface PatronRepository {
    void add(Patron patron);

    void update(Patron patron);

    void remove(String patronId);

    Optional<Patron> findById(String patronId);

    List<Patron> listAll();
}
