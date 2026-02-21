package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.Product;
import hibernate.User;
import hibernate.Wishlist;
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
@WebServlet(name = "RemoveFromWhishlist", urlPatterns = {"/RemoveFromWhishlist"})
public class RemoveFromWhishlist extends HttpServlet {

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
                    Criteria c1 = s.createCriteria(Wishlist.class);
                    c1.add(Restrictions.eq("user", user));
                    c1.add(Restrictions.eq("product", product));
                    Wishlist wishlist = (Wishlist) c1.uniqueResult(); // Get the wishlist entry

                    if (wishlist != null) { // Product found in wishlist
                        s.delete(wishlist); // Remove the product from the wishlist
                        tr.commit();
                        responseObject.addProperty("status", true);
                        responseObject.addProperty("message", "Product removed from wishlist successfully");
                    } else {
                        responseObject.addProperty("message", "Product not found in wishlist");
                    }
                } else { // User is not logged in, handle session wishlist
                    HttpSession ses = request.getSession();
                    ArrayList<Wishlist> sessionList = (ArrayList<Wishlist>) ses.getAttribute("sessionWishlist");
                    if (sessionList != null) {
                        Wishlist foundedWishlist = null;
                        for (Wishlist wishlist : sessionList) {
                            if (wishlist.getProduct().getId() == product.getId()) {
                                foundedWishlist = wishlist; // Found the product in session wishlist
                                break;
                            }
                        }
                        if (foundedWishlist != null) {
                            sessionList.remove(foundedWishlist); // Remove from session wishlist
                            responseObject.addProperty("status", true);
                            responseObject.addProperty("message", "Product removed from session wishlist");
                        } else {
                            responseObject.addProperty("message", "Product not found in session wishlist");
                        }
                    } else {
                        responseObject.addProperty("message", "Session wishlist is empty");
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
