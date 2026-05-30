package com.airtribe.libraryManagement.entity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class Patron {
    private final String id;
    private String name;
    private String email;
    private final List<String> borrowHistory; // list of ISBNs
    private final Set<String> reservedIsbns;

    public Patron(String id, String name, String email) {
        this.id = Objects.requireNonNull(id);
        this.name = name;
        this.email = email;
        this.borrowHistory = new ArrayList<>();
        this.reservedIsbns = new HashSet<>();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public List<String> getBorrowHistory() {
        return borrowHistory;
    }

    public Set<String> getReservedIsbns() {
        return reservedIsbns;
    }

    public void addBorrowedIsbn(String isbn) {
        this.borrowHistory.add(isbn);
    }

    public void addReservation(String isbn) {
        this.reservedIsbns.add(isbn);
    }

    public void removeReservation(String isbn) {
        this.reservedIsbns.remove(isbn);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Patron))
            return false;
        Patron patron = (Patron) o;
        return id.equals(patron.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Patron{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                '}';
    }
}
