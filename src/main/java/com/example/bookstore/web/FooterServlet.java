package com.example.bookstore.web;

import jakarta.servlet.http.*;
import java.io.IOException;

public class FooterServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse res)throws IOException{res.getWriter().println("<footer><small>Servlet and HTML learning project · No database or external framework</small></footer>");}
    @Override protected void doPost(HttpServletRequest req,HttpServletResponse res)throws IOException{doGet(req,res);}
}
