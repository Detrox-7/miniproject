package com.example.bookstore.web;

import com.example.bookstore.support.Html;
import jakarta.servlet.http.*;
import jakarta.servlet.*;
import java.io.IOException;

public class ErrorServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse res)throws IOException{
        Object status=req.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);int code=status instanceof Integer i?i:500;String message=code==400?"The submitted book ID or quantity is invalid.":code==404?"The requested page or book was not found.":code==405?"That action is not allowed.":"Something went wrong while processing your request.";
        res.setStatus(code);res.setContentType("text/html;charset=UTF-8");res.getWriter().println("<!doctype html><html lang=\"en\"><meta charset=\"utf-8\"><title>Error "+code+"</title><body>");
        try { req.getRequestDispatcher("/header").include(req,res); } catch(ServletException ex) { getServletContext().log("Could not render error page header",ex); }
        res.getWriter().println("<main><h1>Error "+code+"</h1><p>"+Html.e(message)+"</p><p><a href=\""+res.encodeURL(req.getContextPath()+"/login")+"\">Return to sign in</a></p></main>");
        try { req.getRequestDispatcher("/footer").include(req,res); } catch(ServletException ex) { getServletContext().log("Could not render error page footer",ex); }
        res.getWriter().println("</body></html>");
    }
    @Override protected void doPost(HttpServletRequest req,HttpServletResponse res)throws IOException{doGet(req,res);}
}
