package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Cart;
import hibernate.HibernateUtil;
import hibernate.Product;
import hibernate.User;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author DEWMINI
 */
@WebServlet(name = "RemoveFromCart", urlPatterns = {"/RemoveFromCart"})
public class RemoveFromCart extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String prId = request.getParameter("prId");
        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        if (!Util.isInteger(prId)) {
            responseObject.addProperty("message", "Invalid product Id!");
        } else {
            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session s = sf.openSession();
            Transaction tr = s.beginTransaction();

            Product product = (Product) s.get(Product.class, Integer.valueOf(prId));
            if (product == null) {
                responseObject.addProperty("message", "Product not found");
            } else {
                User user = (User ) request.getSession().getAttribute("user");
                if (user != null) { // User is logged in
                    Criteria c1 = s.createCriteria(Cart.class);
                    c1.add(Restrictions.eq("user", user));
                    c1.add(Restrictions.eq("product", product));
                    Cart cart = (Cart) c1.uniqueResult();

                    if (cart != null) { // Product found in cart
                        s.delete(cart); // Remove the product from the cart
                        tr.commit();
                        responseObject.addProperty("status", true);
                        responseObject.addProperty("message", "Product removed from cart successfully");
                    } else {
                        responseObject.addProperty("message", "Product not found in cart");
                    }
                } else { // User is not logged in, handle session cart
                    HttpSession ses = request.getSession();
                    ArrayList<Cart> sessionListcart = (ArrayList<Cart>) ses.getAttribute("sessionCart");
                    if (sessionListcart != null) {
                        Cart foundedCart = null;
                        for (Cart cart : sessionListcart) {
                            if (cart.getProduct().getId() == product.getId()) {
                                foundedCart = cart; // Found the product in session cart
                                break;
                            }
                        }
                        if (foundedCart != null) {
                            sessionListcart.remove(foundedCart); // Remove from session cart
                            responseObject.addProperty("status", true);
                            responseObject.addProperty("message", "Product removed from session cart");
                        } else {
                            responseObject.addProperty("message", "Product not found in session cart");
                        }
                    } else {
                        responseObject.addProperty("message", "Session cart is empty");
                    }
                }
            }
            s.close(); // Close the session
        }

        response.setContentType("application/json");
        String toJson = gson.toJson(responseObject);
        response.getWriter().write(toJson);
    }
    
}
