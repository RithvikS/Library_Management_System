package com.airtribe.libraryManagement.service;

import com.airtribe.libraryManagement.entity.Book;
import com.airtribe.libraryManagement.entity.Patron;
import com.airtribe.libraryManagement.repo.BookRepository;
import com.airtribe.libraryManagement.repo.PatronRepository;
import com.airtribe.libraryManagement.util.NotificationService;
import java.util.Optional;
import java.util.logging.Logger;

public class LendingService {
    private static final Logger logger = Logger.getLogger(LendingService.class.getName());

    private final BookRepository bookRepository;
    private final PatronRepository patronRepository;
    private final ReservationService reservationService;
    private final NotificationService notificationService;

    public LendingService(BookRepository bookRepository,
            PatronRepository patronRepository,
            ReservationService reservationService,
            NotificationService notificationService) {
        this.bookRepository = bookRepository;
        this.patronRepository = patronRepository;
        this.reservationService = reservationService;
        this.notificationService = notificationService;
    }

    public boolean checkout(String isbn, String patronId) {
        Optional<Book> ob = bookRepository.findByIsbn(isbn);
        Optional<Patron> op = patronRepository.findById(patronId);

        if (ob.isEmpty() || op.isEmpty()) {
            logger.warning(String.format("Checkout failed: book or patron not found (%s / %s)", isbn, patronId));
            return false;
        }

        Book book = ob.get();
        Patron patron = op.get();

        if (!book.isAvailable()) {
            logger.info(String.format("Book %s is not available for checkout", isbn));
            return false;
        }

        // If there are reservations, only allow if the patron is next
        if (reservationService.hasReservations(isbn)) {
            // naive: only allow if patron is next in queue
            // popNextPatron will remove; peek behavior not implemented here
            // For simplicity, require that patron has a reservation
            if (!patron.getReservedIsbns().contains(isbn)) {
                logger.info(String.format("Book %s has reservations; patron %s cannot checkout", isbn, patronId));
                return false;
            }
            // remove reservation for this patron
            reservationService.cancelReservation(isbn, patronId);
            patron.removeReservation(isbn);
            patronRepository.update(patron);
        }

        book.setAvailable(false);
        bookRepository.update(book);

        patron.addBorrowedIsbn(isbn);
        patronRepository.update(patron);

        logger.info(String.format("Patron %s checked out book %s", patronId, isbn));
        return true;
    }

    public boolean returnBook(String isbn, String patronId) {
        Optional<Book> ob = bookRepository.findByIsbn(isbn);
        if (ob.isEmpty()) {
            logger.warning(String.format("Return failed: book not found %s", isbn));
            return false;
        }

        Book book = ob.get();
        book.setAvailable(true);
        bookRepository.update(book);

        // If reservations exist, notify next patron
        reservationService.popNextPatron(isbn).ifPresent(nextPatronId -> {
            // mark reserved for next patron and notify
            notificationService.notifyPatronReservationAvailable(nextPatronId, isbn);
        });

        logger.info(String.format("Book %s returned by %s", isbn, patronId));
        return true;
    }
}
