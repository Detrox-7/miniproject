package com.example.bookstore.web;

import com.example.bookstore.support.Store;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

@WebListener
public class StoreListener implements ServletContextListener, HttpSessionListener {
    @Override public void contextInitialized(ServletContextEvent event) {
        ServletContext context = event.getServletContext();
        context.setAttribute(Store.BOOKS, Store.books());
        context.setAttribute(Store.ACTIVE, new AtomicInteger());
        context.setAttribute(Store.VISITS, new AtomicLong());
        context.log("Online Book Store started; catalogue loaded.");
    }
    @Override public void contextDestroyed(ServletContextEvent event) { event.getServletContext().log("Online Book Store stopped."); }
    @Override public void sessionCreated(HttpSessionEvent event) { counter(event).incrementAndGet(); }
    @Override public void sessionDestroyed(HttpSessionEvent event) { counter(event).updateAndGet(n -> Math.max(0, n - 1)); }
    private AtomicInteger counter(HttpSessionEvent event) {
        Object value = event.getSession().getServletContext().getAttribute(Store.ACTIVE);
        return value instanceof AtomicInteger count ? count : new AtomicInteger();
    }
}
