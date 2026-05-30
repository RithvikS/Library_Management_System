package com.airtribe.libraryManagement;

import com.airtribe.libraryManagement.entity.Book;
import com.airtribe.libraryManagement.entity.Branch;
import com.airtribe.libraryManagement.entity.Patron;
import com.airtribe.libraryManagement.factory.RepositoryFactory;
import com.airtribe.libraryManagement.repo.BookRepository;
import com.airtribe.libraryManagement.repo.PatronRepository;
import com.airtribe.libraryManagement.service.*;
import com.airtribe.libraryManagement.util.NotificationService;
import java.util.List;
import java.util.Scanner;
import java.util.logging.Logger;

public class App {
    private static final Logger logger = Logger.getLogger(App.class.getName());

    private static BookRepository bookRepo;
    private static PatronRepository patronRepo;
    private static ReservationService reservationService;
    private static NotificationService notificationService;
    private static LendingService lendingService;
    private static SearchService searchService;
    private static RecommendationService recommendationService;
    private static BranchService branchService;
    private static Scanner scanner;

    public static void main(String[] args) {
        // Initialize repositories
        bookRepo = RepositoryFactory.createBookRepository();
        patronRepo = RepositoryFactory.createPatronRepository();

        // Initialize services
        reservationService = new ReservationService();
        notificationService = new NotificationService();
        lendingService = new LendingService(bookRepo, patronRepo, reservationService, notificationService);
        searchService = new SearchService(bookRepo);
        RecommendationStrategy recStrategy = new SimpleRecommendationStrategy(patronRepo, bookRepo);
        recommendationService = new RecommendationService(recStrategy, bookRepo);
        branchService = new BranchService(bookRepo);

        scanner = new Scanner(System.in);

        logger.info("=== Welcome to Library Management System ===");
        initializeBranches();

        boolean running = true;
        while (running) {
            displayMenu();
            System.out.print("Enter your choice: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    addBook();
                    break;
                case "2":
                    addPatron();
                    break;
                case "3":
                    checkoutBook();
                    break;
                case "4":
                    returnBook();
                    break;
                case "5":
                    searchBooks();
                    break;
                case "6":
                    reserveBook();
                    break;
                case "7":
                    viewBooksInBranch();
                    break;
                case "8":
                    transferBook();
                    break;
                case "9":
                    getRecommendations();
                    break;
                case "10":
                    running = false;
                    System.out.println("Thank you for using Library Management System. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
            System.out.println();
        }

        scanner.close();
    }

    private static void displayMenu() {
        System.out.println("\n========== LIBRARY MANAGEMENT SYSTEM ==========");
        System.out.println("1.  Add a Book");
        System.out.println("2.  Add a Patron");
        System.out.println("3.  Checkout a Book");
        System.out.println("4.  Return a Book");
        System.out.println("5.  Search Books");
        System.out.println("6.  Reserve a Book");
        System.out.println("7.  View Books in Branch");
        System.out.println("8.  Transfer Book Between Branches");
        System.out.println("9.  Get Recommendations for Patron");
        System.out.println("10. Exit");
        System.out.println("==============================================");
    }

    private static void initializeBranches() {
        System.out.println("\n=== Initializing Branches ===");
        new Branch("branch-downtown", "Downtown Library");
        new Branch("branch-mall", "Mall Library");
        System.out.println("Created branches: Downtown Library, Mall Library");
    }

    private static void addBook() {
        System.out.println("\n--- Add a New Book ---");
        System.out.print("Enter ISBN: ");
        String isbn = scanner.nextLine().trim();
        System.out.print("Enter Title: ");
        String title = scanner.nextLine().trim();
        System.out.print("Enter Author: ");
        String author = scanner.nextLine().trim();
        System.out.print("Enter Publication Year: ");
        int year = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Enter Branch ID (branch-downtown/branch-mall): ");
        String branchId = scanner.nextLine().trim();

        Book book = new Book(isbn, title, author, year);
        book.setBranchId(branchId);
        bookRepo.add(book);
        System.out.println("✓ Book added successfully!");
    }

    private static void addPatron() {
        System.out.println("\n--- Add a New Patron ---");
        System.out.print("Enter Patron ID: ");
        String patronId = scanner.nextLine().trim();
        System.out.print("Enter Patron Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Enter Email: ");
        String email = scanner.nextLine().trim();

        Patron patron = new Patron(patronId, name, email);
        patronRepo.add(patron);
        System.out.println("✓ Patron added successfully!");
    }

    private static void checkoutBook() {
        System.out.println("\n--- Checkout a Book ---");
        System.out.print("Enter ISBN: ");
        String isbn = scanner.nextLine().trim();
        System.out.print("Enter Patron ID: ");
        String patronId = scanner.nextLine().trim();

        boolean success = lendingService.checkout(isbn, patronId);
        if (success) {
            System.out.println("✓ Book checked out successfully!");
        } else {
            System.out.println("✗ Checkout failed. Book may not be available or not found.");
        }
    }

    private static void returnBook() {
        System.out.println("\n--- Return a Book ---");
        System.out.print("Enter ISBN: ");
        String isbn = scanner.nextLine().trim();
        System.out.print("Enter Patron ID: ");
        String patronId = scanner.nextLine().trim();

        boolean success = lendingService.returnBook(isbn, patronId);
        if (success) {
            System.out.println("✓ Book returned successfully!");
        } else {
            System.out.println("✗ Return failed. Book not found.");
        }
    }

    private static void searchBooks() {
        System.out.println("\n--- Search Books ---");
        System.out.println("1. Search by ISBN");
        System.out.println("2. Search by Title");
        System.out.println("3. Search by Author");
        System.out.print("Enter search type (1-3): ");
        String type = scanner.nextLine().trim();

        switch (type) {
            case "1":
                System.out.print("Enter ISBN: ");
                String isbn = scanner.nextLine().trim();
                var bookOpt = searchService.findByIsbn(isbn);
                if (bookOpt.isPresent()) {
                    System.out.println("Found: " + bookOpt.get());
                } else {
                    System.out.println("Book not found.");
                }
                break;
            case "2":
                System.out.print("Enter Title (partial or full): ");
                String title = scanner.nextLine().trim();
                List<Book> titleResults = searchService.findByTitle(title);
                displaySearchResults(titleResults);
                break;
            case "3":
                System.out.print("Enter Author Name (partial or full): ");
                String author = scanner.nextLine().trim();
                List<Book> authorResults = searchService.findByAuthor(author);
                displaySearchResults(authorResults);
                break;
            default:
                System.out.println("Invalid search type.");
        }
    }

    private static void reserveBook() {
        System.out.println("\n--- Reserve a Book ---");
        System.out.print("Enter ISBN: ");
        String isbn = scanner.nextLine().trim();
        System.out.print("Enter Patron ID: ");
        String patronId = scanner.nextLine().trim();

        reservationService.reserve(isbn, patronId);
        var patron = patronRepo.findById(patronId);
        if (patron.isPresent()) {
            patron.get().addReservation(isbn);
            patronRepo.update(patron.get());
            System.out.println("✓ Book reserved successfully!");
        } else {
            System.out.println("✗ Patron not found.");
        }
    }

    private static void viewBooksInBranch() {
        System.out.println("\n--- View Books in Branch ---");
        System.out.println("Available Branches:");
        System.out.println("1. branch-downtown (Downtown Library)");
        System.out.println("2. branch-mall (Mall Library)");
        System.out.print("Enter branch ID: ");
        String branchId = scanner.nextLine().trim();

        System.out.println("\n1. View All Books");
        System.out.println("2. View Available Books Only");
        System.out.print("Enter view type (1-2): ");
        String viewType = scanner.nextLine().trim();

        List<Book> books;
        if (viewType.equals("1")) {
            books = branchService.getBooksInBranch(branchId);
            System.out.println("All books in " + branchId + ":");
        } else if (viewType.equals("2")) {
            books = branchService.getAvailableBooksInBranch(branchId);
            System.out.println("Available books in " + branchId + ":");
        } else {
            System.out.println("Invalid view type.");
            return;
        }

        if (books.isEmpty()) {
            System.out.println("No books found in this branch.");
        } else {
            for (Book book : books) {
                System.out.println("  - " + book.getTitle() + " by " + book.getAuthor() + " (ISBN: "
                        + book.getIsbn() + ") [" + (book.isAvailable() ? "Available" : "Checked Out") + "]");
            }
        }
    }

    private static void transferBook() {
        System.out.println("\n--- Transfer Book Between Branches ---");
        System.out.print("Enter ISBN: ");
        String isbn = scanner.nextLine().trim();
        System.out.print("Enter Source Branch ID (branch-downtown/branch-mall): ");
        String fromBranch = scanner.nextLine().trim();
        System.out.print("Enter Destination Branch ID (branch-downtown/branch-mall): ");
        String toBranch = scanner.nextLine().trim();

        boolean success = branchService.transferBook(isbn, fromBranch, toBranch);
        if (success) {
            System.out.println("✓ Book transferred successfully!");
        } else {
            System.out.println("✗ Transfer failed. Check ISBN and branch IDs.");
        }
    }

    private static void getRecommendations() {
        System.out.println("\n--- Get Recommendations for Patron ---");
        System.out.print("Enter Patron ID: ");
        String patronId = scanner.nextLine().trim();

        List<Book> recommendations = recommendationService.recommendFor(patronId);
        if (recommendations.isEmpty()) {
            System.out.println("No recommendations available for this patron.");
        } else {
            System.out.println("Recommended books for patron " + patronId + ":");
            for (Book book : recommendations) {
                System.out.println("  - " + book.getTitle() + " by " + book.getAuthor());
            }
        }
    }

    private static void displaySearchResults(List<Book> results) {
        if (results.isEmpty()) {
            System.out.println("No books found matching your search.");
        } else {
            System.out.println("Found " + results.size() + " book(s):");
            for (Book book : results) {
                System.out
                        .println("  - " + book.getTitle() + " by " + book.getAuthor() + " (" + book.getPublicationYear()
                                + ") [ISBN: " + book.getIsbn() + "]");
            }
        }
    }
}
