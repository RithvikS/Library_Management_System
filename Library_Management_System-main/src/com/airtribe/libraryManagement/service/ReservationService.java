package com.airtribe.libraryManagement.service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

public class ReservationService {
    private static final Logger logger = Logger.getLogger(ReservationService.class.getName());

    // isbn -> queue of patronIds
    private final Map<String, Queue<String>> reservations = new ConcurrentHashMap<>();

    public synchronized void reserve(String isbn, String patronId) {
        reservations.computeIfAbsent(isbn, k -> new ArrayDeque<>()).add(patronId);
        logger.info(String.format("Patron %s reserved ISBN %s", patronId, isbn));
    }

    public synchronized Optional<String> popNextPatron(String isbn) {
        Queue<String> q = reservations.get(isbn);
        if (q == null || q.isEmpty())
            return Optional.empty();
        String next = q.poll();
        if (q.isEmpty())
            reservations.remove(isbn);
        return Optional.ofNullable(next);
    }

    public synchronized boolean hasReservations(String isbn) {
        Queue<String> q = reservations.get(isbn);
        return q != null && !q.isEmpty();
    }

    public synchronized void cancelReservation(String isbn, String patronId) {
        Queue<String> q = reservations.get(isbn);
        if (q != null) {
            q.remove(patronId);
            if (q.isEmpty())
                reservations.remove(isbn);
        }
        logger.info(String.format("Patron %s canceled reservation for %s", patronId, isbn));
    }
}
