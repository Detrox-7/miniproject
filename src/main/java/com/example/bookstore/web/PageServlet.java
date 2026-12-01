package com.example.bookstore.web;

import com.example.bookstore.model.Book;
import com.example.bookstore.model.Cart;
import com.example.bookstore.support.Html;
import com.example.bookstore.support.Store;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class PageServlet extends HttpServlet {
    private List<Book> catalogue;
    private String currency;
    @SuppressWarnings("unchecked")
    @Override public void init() throws ServletException {
        catalogue = (List<Book>) getServletContext().getAttribute(Store.BOOKS);
        if (catalogue == null) throw new ServletException("Catalogue was not initialized");
        currency = getServletConfig().getInitParameter("currency");
        if (currency == null || currency.isBlank()) currency = "Rs.";
    }
    @Override public void destroy() { getServletContext().log("PageServlet destroyed."); }
    private String url(HttpServletResponse res, String path) { return res.encodeURL(getServletContext().getContextPath() + path); }
    private void start(HttpServletRequest req, HttpServletResponse res, String title) throws IOException, ServletException {
        res.setContentType("text/html;charset=UTF-8");
        res.setHeader("X-Content-Type-Options", "nosniff");
        res.setHeader("Cache-Control", "no-store");
        var out = res.getWriter();
        out.println("<!doctype html><html lang=\"en\"><head><meta charset=\"utf-8\"><meta name=\"viewport\" content=\"width=device-width,initial-scale=1\"><title>" + Html.e(title) + "</title><style>body{font:16px system-ui,sans-serif;max-width:960px;margin:2rem auto;padding:0 1rem;color:#202635}header,footer{padding:1rem 0;border-bottom:1px solid #ccd2dc}footer{border-top:1px solid #ccd2dc;border-bottom:0;margin-top:2rem}nav a{margin-right:1rem}table{border-collapse:collapse;width:100%;margin:1rem 0}td,th{padding:.65rem;border:1px solid #ccd2dc;text-align:left}button{padding:.4rem .7rem}.error{color:#a21d2b}.total{font-weight:bold}.inline{display:inline}input{padding:.4rem}</style></head><body>");
        req.getRequestDispatcher("/header").include(req, res);
        req.setAttribute("pageTitle", title);
        out.println("<main><h1>" + Html.e(title) + "</h1>");
    }
    private void end(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
        res.getWriter().println("</main>");
        req.getRequestDispatcher("/footer").include(req, res);
        res.getWriter().println("</body></html>");
    }
    private Book find(int id) { return catalogue.stream().filter(b -> b.id() == id).findFirst().orElse(null); }
    private Cart cart(HttpServletRequest req) { HttpSession s = req.getSession(); Object existing = s.getAttribute("cart"); if (existing instanceof Cart c) return c; Cart c = new Cart(); s.setAttribute("cart", c); return c; }
    private BigDecimal total(Map<Integer,Integer> items) { BigDecimal sum = BigDecimal.ZERO; for (var entry : items.entrySet()) { Book b = find(entry.getKey()); if (b != null) sum = sum.add(b.price().multiply(BigDecimal.valueOf(entry.getValue()))); } return sum; }
    private String money(BigDecimal amount) { return currency + " " + amount.setScale(2); }
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
        String path = req.getServletPath();
        if (path.equals("/login")) { login(req, res); return; }
        if (path.equals("/home")) { home(req, res); return; }
        if (path.equals("/catalog")) { catalog(req, res); return; }
        if (path.equals("/cart")) { cartPage(req, res); return; }
        if (path.equals("/checkout")) { res.sendError(405, "Checkout requires POST"); return; }
        res.sendError(404);
    }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
        req.setCharacterEncoding("UTF-8");
        switch (req.getServletPath()) {
            case "/login" -> doLogin(req, res);
            case "/cart/add" -> mutate(req, res, false);
            case "/cart/remove" -> mutate(req, res, true);
            case "/checkout" -> checkout(req, res);
            case "/logout" -> { HttpSession s = req.getSession(false); if (s != null) s.invalidate(); res.sendRedirect(res.encodeRedirectURL(req.getContextPath() + "/login?loggedOut=1")); }
            default -> res.sendError(404);
        }
    }
    private void login(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
        start(req, res, "Sign in");
        String error = (String) req.getAttribute("error");
        if (error != null) res.getWriter().println("<p class=\"error\">" + Html.e(error) + "</p>");
        if ("1".equals(req.getParameter("loggedOut"))) res.getWriter().println("<p>You have signed out.</p>");
        String remembered = "";
        Cookie[] cookies = req.getCookies();
        if (cookies != null) for (Cookie c : cookies) if (c.getName().equals("rememberedUsername")) remembered = c.getValue();
        var out = res.getWriter();
        out.println("<p>Sign in to browse the book catalogue.</p><form method=\"post\" action=\"" + url(res, "/login") + "\"><label>Username <input name=\"username\" required maxlength=\"40\" autocomplete=\"username\" value=\"" + Html.e(remembered) + "\"></label> <label>Password <input type=\"password\" name=\"password\" required autocomplete=\"current-password\"></label><p><label><input type=\"checkbox\" name=\"remember\" value=\"yes\"> Remember my username</label></p><button type=\"submit\">Sign in</button></form>");
        end(req, res);
    }
    private void doLogin(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
        String username = req.getParameter("username"), password = req.getParameter("password");
        boolean valid = username != null && password != null && ((username.equals("student") && password.equals("book123")) || (username.equals("admin") && password.equals("admin123")));
        if (!valid) { req.setAttribute("error", "Invalid username or password."); login(req, res); return; }
        if ("yes".equals(req.getParameter("remember"))) { Cookie c = new Cookie("rememberedUsername", username); c.setMaxAge(30 * 24 * 60 * 60); c.setHttpOnly(true); c.setSecure(req.isSecure()); c.setPath(req.getContextPath().isEmpty() ? "/" : req.getContextPath()); res.addCookie(c); }
        else { Cookie c = new Cookie("rememberedUsername", ""); c.setMaxAge(0); c.setHttpOnly(true); c.setPath(req.getContextPath().isEmpty() ? "/" : req.getContextPath()); res.addCookie(c); }
        HttpSession old = req.getSession(false); if (old != null) old.invalidate();
        HttpSession session = req.getSession(true); req.changeSessionId(); session.setAttribute("user", username); session.setAttribute("cart", new Cart());
        res.sendRedirect(url(res, "/home"));
    }
    private void home(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
        ((AtomicLong)getServletContext().getAttribute(Store.VISITS)).incrementAndGet();
        AtomicInteger active = (AtomicInteger)getServletContext().getAttribute(Store.ACTIVE);
        AtomicLong visits = (AtomicLong)getServletContext().getAttribute(Store.VISITS);
        start(req, res, "Welcome");
        res.getWriter().println("<p>Browse the catalogue, add books to your cart, and check out.</p><p>Active sessions: " + active.get() + "</p><p>Home page visits: " + visits.get() + "</p><p><a href=\"" + url(res, "/catalog") + "\">Browse books</a></p>");
        end(req, res);
    }
    private void catalog(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
        start(req, res, "Book catalogue"); var out = res.getWriter(); out.println("<table><thead><tr><th>ID</th><th>Title</th><th>Author</th><th>Price</th><th></th></tr></thead><tbody>");
        for (Book b : catalogue) out.println("<tr><td>"+b.id()+"</td><td>"+Html.e(b.title())+"</td><td>"+Html.e(b.author())+"</td><td>"+money(b.price())+"</td><td><form method=\"post\" action=\""+url(res,"/cart/add")+"\"><input type=\"hidden\" name=\"id\" value=\""+b.id()+"\"><label>Qty <input type=\"number\" name=\"quantity\" value=\"1\" min=\"1\" max=\"99\" required></label> <button>Add to cart</button></form></td></tr>");
        out.println("</tbody></table>"); end(req,res);
    }
    private void cartPage(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
        Cart cart = cart(req); Map<Integer,Integer> items = cart.snapshot(); start(req,res,"Your cart"); var out=res.getWriter();
        if(items.isEmpty()) out.println("<p>Your cart is empty.</p>"); else {
            out.println("<table><thead><tr><th>Book</th><th>Unit price</th><th>Quantity</th><th>Line total</th><th></th></tr></thead><tbody>");
            for(var e:items.entrySet()){Book b=find(e.getKey());if(b==null)continue;out.println("<tr><td>"+Html.e(b.title())+"</td><td>"+money(b.price())+"</td><td>"+e.getValue()+"</td><td>"+money(b.price().multiply(BigDecimal.valueOf(e.getValue())))+"</td><td><form method=\"post\" action=\""+url(res,"/cart/remove")+"\"><input type=\"hidden\" name=\"id\" value=\""+b.id()+"\"><button>Remove</button></form></td></tr>");}
            out.println("</tbody></table><p class=\"total\">Total: "+money(total(items))+"</p><form method=\"post\" action=\""+url(res,"/checkout")+"\"><button>Checkout</button></form>");
        }
        end(req,res);
    }
    private void mutate(HttpServletRequest req,HttpServletResponse res,boolean remove)throws IOException,ServletException{
        int id, quantity=1;try{id=Integer.parseInt(req.getParameter("id"));if(!remove){quantity=Integer.parseInt(req.getParameter("quantity"));if(quantity<1||quantity>99)throw new NumberFormatException();}}catch(Exception ex){res.sendError(400,"Invalid book ID or quantity");return;}
        if(find(id)==null){res.sendError(404,"Unknown book ID");return;} Cart cart=cart(req);if(remove)cart.remove(id);else cart.add(id,quantity);res.sendRedirect(url(res,"/cart"));
    }
    private void checkout(HttpServletRequest req,HttpServletResponse res)throws IOException,ServletException{
        Cart cart=cart(req);Map<Integer,Integer> items=cart.snapshot();if(items.isEmpty()){res.sendRedirect(url(res,"/cart"));return;}
        start(req,res,"Order confirmation");var out=res.getWriter();out.println("<p>Thank you, "+Html.e((String)req.getSession().getAttribute("user"))+". Your order is confirmed.</p><ul>");
        for(var e:items.entrySet()){Book b=find(e.getKey());if(b!=null)out.println("<li>"+Html.e(b.title())+" × "+e.getValue()+" — "+money(b.price().multiply(BigDecimal.valueOf(e.getValue())))+"</li>");}
        out.println("</ul><p class=\"total\">Order total: "+money(total(items))+"</p><p>Your cart has been emptied.</p><p><a href=\""+url(res,"/catalog")+"\">Continue shopping</a></p>");cart.clear();end(req,res);
    }
}
