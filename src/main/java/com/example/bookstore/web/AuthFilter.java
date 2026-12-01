package com.example.bookstore.web;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public class AuthFilter implements Filter {
    @Override public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        String path = req.getRequestURI().substring(req.getContextPath().length());
        if (path.equals("/login") || path.equals("/error")) { chain.doFilter(request, response); return; }
        var session = req.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            res.sendRedirect(res.encodeRedirectURL(req.getContextPath() + "/login"));
            return;
        }
        chain.doFilter(request, response);
    }
}
