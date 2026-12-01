package com.example.bookstore.web;

import com.example.bookstore.support.Html;
import jakarta.servlet.http.*;
import jakarta.servlet.*;
import java.io.IOException;

public class HeaderServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse res)throws IOException{
        res.setContentType("text/html;charset=UTF-8");var out=res.getWriter();String ctx=req.getContextPath();
        String storeName=req.getServletContext().getInitParameter("storeName");if(storeName==null||storeName.isBlank())storeName="Online Book Store";
        out.println("<header><strong>"+Html.e(storeName)+"</strong><nav>");
        HttpSession s=req.getSession(false);if(s!=null&&s.getAttribute("user")!=null){String user=Html.e((String)s.getAttribute("user"));out.println("<span>Signed in as "+user+"</span> <a href=\""+res.encodeURL(ctx+"/home")+"\">Home</a> <a href=\""+res.encodeURL(ctx+"/catalog")+"\">Catalogue</a> <a href=\""+res.encodeURL(ctx+"/cart")+"\">Cart</a> <form class=\"inline\" method=\"post\" action=\""+res.encodeURL(ctx+"/logout")+"\"><button>Sign out</button></form>");}else out.println("<a href=\""+res.encodeURL(ctx+"/login")+"\">Sign in</a>");out.println("</nav></header>");
    }
    @Override protected void doPost(HttpServletRequest req,HttpServletResponse res)throws IOException{doGet(req,res);}
}
