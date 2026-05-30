package com.airtribe.libraryManagement.service;

import com.airtribe.libraryManagement.entity.Book;
import com.airtribe.libraryManagement.repo.BookRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * Service to manage multi-branch operations including book transfers.
 * Handles transferring books between library branches and branch-specific
 * queries.
 */
public class BranchService {
    private static final Logger logger = Logger.getLogger(BranchService.class.getName());

    private final BookRepository bookRepository;

    public BranchService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    /**
     * Transfer a book from one branch to another.
     * Book must be available in the source branch.
     *
     * @param isbn         the ISBN of the book to transfer
     * @param fromBranchId the source branch ID
     * @param toBranchId   the destination branch ID
     * @return true if transfer was successful, false otherwise
     */
    public boolean transferBook(String isbn, String fromBranchId, String toBranchId) {
        Optional<Book> bookOpt = bookRepository.findByIsbn(isbn);

        if (!bookOpt.isPresent()) {
            logger.warning(String.format("Transfer failed: book not found (ISBN: %s)", isbn));
            return false;
        }

        Book book = bookOpt.get();

        // Check if book is in source branch
        if (!fromBranchId.equals(book.getBranchId())) {
            logger.warning(String.format(
                    "Transfer failed: book %s is not in branch %s (currently in %s)",
                    isbn, fromBranchId, book.getBranchId()));
            return false;
        }

        // Book must be available to transfer
        if (!book.isAvailable()) {
            logger.warning(String.format(
                    "Transfer failed: book %s is not available (checked out or reserved)",
                    isbn));
            return false;
        }

        // Perform transfer
        book.setBranchId(toBranchId);
        bookRepository.update(book);

        logger.info(String.format(
                "Book %s (ISBN: %s) transferred from branch %s to branch %s",
                book.getTitle(), isbn, fromBranchId, toBranchId));

        return true;
    }

    /**
     * Get all available books in a specific branch.
     *
     * @param branchId the branch ID
     * @return list of available books in the branch
     */
    public List<Book> getAvailableBooksInBranch(String branchId) {
        List<Book> result = new ArrayList<>();
        List<Book> allBooks = bookRepository.listAll();

        for (Book book : allBooks) {
            if (branchId.equals(book.getBranchId()) && book.isAvailable()) {
                result.add(book);
            }
        }

        return result;
    }

    /**
     * Get all books (including checked out) in a specific branch.
     *
     * @param branchId the branch ID
     * @return list of all books in the branch
     */
    public List<Book> getBooksInBranch(String branchId) {
        List<Book> result = new ArrayList<>();
        List<Book> allBooks = bookRepository.listAll();

        for (Book book : allBooks) {
            if (branchId.equals(book.getBranchId())) {
                result.add(book);
            }
        }

        return result;
    }

    /**
     * Search for a book in a specific branch by title.
     *
     * @param title    the title to search for
     * @param branchId the branch ID
     * @return list of matching books in the branch
     */
    public List<Book> searchByTitleInBranch(String title, String branchId) {
        List<Book> result = new ArrayList<>();
        List<Book> titleMatches = bookRepository.findByTitle(title);

        for (Book book : titleMatches) {
            if (branchId.equals(book.getBranchId())) {
                result.add(book);
            }
        }

        return result;
    }

    /**
     * Search for a book in a specific branch by author.
     *
     * @param author   the author to search for
     * @param branchId the branch ID
     * @return list of matching books in the branch
     */
    public List<Book> searchByAuthorInBranch(String author, String branchId) {
        List<Book> result = new ArrayList<>();
        List<Book> authorMatches = bookRepository.findByAuthor(author);

        for (Book book : authorMatches) {
            if (branchId.equals(book.getBranchId())) {
                result.add(book);
            }
        }

        return result;
    }
}
