package com.example.bookstore.model;

import java.math.BigDecimal;

public record Book(int id, String title, String author, BigDecimal price) { }
