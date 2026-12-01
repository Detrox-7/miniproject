package com.example.bookstore.support;

import com.example.bookstore.model.Book;
import java.math.BigDecimal;
import java.util.List;

public final class Store {
    public static final String BOOKS = "catalogue";
    public static final String ACTIVE = "activeSessions";
    public static final String VISITS = "visitCount";
    private Store() { }
    public static List<Book> books() {
        return List.of(
            new Book(1, "The Hobbit", "J. R. R. Tolkien", new BigDecimal("399.00")),
            new Book(2, "Pride and Prejudice", "Jane Austen", new BigDecimal("299.00")),
            new Book(3, "The Jungle Book", "Rudyard Kipling", new BigDecimal("249.00")),
            new Book(4, "A Study in Scarlet", "Arthur Conan Doyle", new BigDecimal("199.00")),
            new Book(5, "Little Women", "Louisa May Alcott", new BigDecimal("349.00"))
        );
    }
}
