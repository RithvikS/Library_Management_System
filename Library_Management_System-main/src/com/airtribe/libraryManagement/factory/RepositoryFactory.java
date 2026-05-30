package com.airtribe.libraryManagement.factory;

import com.airtribe.libraryManagement.repo.*;

public final class RepositoryFactory {
    private RepositoryFactory() {}

    public static BookRepository createBookRepository() {
        return new InMemoryBookRepository();
    }

    public static PatronRepository createPatronRepository() {
        return new InMemoryPatronRepository();
    }
}
