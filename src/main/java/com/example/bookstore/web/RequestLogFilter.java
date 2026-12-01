package com.example.bookstore.web;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public class RequestLogFilter implements Filter {
    @Override public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        long started = System.nanoTime();
        try { chain.doFilter(request, response); }
        finally {
            req.getServletContext().log(req.getMethod() + " " + req.getRequestURI() + " -> " + res.getStatus() + " (" + ((System.nanoTime() - started) / 1_000_000) + " ms) from " + req.getRemoteAddr());
        }
    }
}
