package com.example.bookstore.model;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

public final class Cart implements Serializable {
    private static final long serialVersionUID = 1L;
    private final Map<Integer, Integer> quantities = new LinkedHashMap<>();
    public synchronized void add(int id, int quantity) { quantities.merge(id, quantity, (a, b) -> Math.min(99, a + b)); }
    public synchronized void remove(int id) { quantities.remove(id); }
    public synchronized Map<Integer, Integer> snapshot() { return Map.copyOf(quantities); }
    public synchronized void clear() { quantities.clear(); }
    public synchronized boolean isEmpty() { return quantities.isEmpty(); }
}
