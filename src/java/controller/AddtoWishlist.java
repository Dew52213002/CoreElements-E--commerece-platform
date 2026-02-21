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
@WebServlet(name = "AddtoWishlist", urlPatterns = {"/AddtoWishlist"})
public class AddtoWishlist extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String prId = request.getParameter("prId");
        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        if (!Util.isInteger(prId)) {
            responseObject.addProperty("message", "Invalid product Id!");
        } else {

            // add-to--process
            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session s = sf.openSession();
            Transaction tr = s.beginTransaction();

            Product product = (Product) s.get(Product.class, Integer.valueOf(prId));
            if (product == null) {
                responseObject.addProperty("message", "Product not found");
            } else { // product available in database
                User user = (User) request.getSession().getAttribute("user");
                HttpSession ses = request.getSession();
                if (user != null) { // add product to database  -> user available
                    Criteria c1 = s.createCriteria(Wishlist.class);
                    c1.add(Restrictions.eq("user", user));
                    c1.add(Restrictions.eq("product", product));
                    if (c1.list().isEmpty()) { // product not available in same product id

                        Wishlist wishlist = new Wishlist();
                        wishlist.setUser(user);
                        wishlist.setProduct(product);

                        s.save(wishlist);
                        tr.commit();
                        responseObject.addProperty("status", true);
                        responseObject.addProperty("message", "Product add to wishlist successfully");
                        responseObject.addProperty("reloadHeaders", true);

                    } else { // product available
                        Wishlist wishlist = (Wishlist) c1.uniqueResult();

                        s.update(wishlist);

                        tr.commit();
                        responseObject.addProperty("status", true);
                        responseObject.addProperty("message", "Product wishlist successfully updated...");
                        responseObject.addProperty("reloadHeaders", true);

                    }
                } else { // add product to session  -> user not avaialble in the HttpSession
                    System.out.println("User  not found in session.");

                    if (ses.getAttribute("sessionWishlist") == null) {
                        ArrayList<Wishlist> sessWishlists = new ArrayList<>();
                        Wishlist wishlist = new Wishlist();
                        wishlist.setUser(null);
                        wishlist.setProduct(product);
                        sessWishlists.add(wishlist);
                        ses.setAttribute("sessionWishlist", sessWishlists);
                        responseObject.addProperty("status", true);
                        responseObject.addProperty("message", "Product added to the wishlist");

                    } else { // sessionWishlist available
                        ArrayList<Wishlist> sessionList = (ArrayList<Wishlist>) ses.getAttribute("sessionWishlist");
                        Wishlist foundedWishlist = null;
                        for (Wishlist wishlist : sessionList) {
                            if (wishlist.getProduct().getId() == product.getId()) {
                                foundedWishlist = wishlist; // reassigned by using the exists 
                                break;
                            }
                        }
                        if (foundedWishlist != null) {

                            foundedWishlist.setUser(null);
                            responseObject.addProperty("status", true);
                            responseObject.addProperty("message", "Product wishlist updated");

                        } else {
                            foundedWishlist = new Wishlist();
                            foundedWishlist.setUser(null);
                            foundedWishlist.setProduct(product);
                            sessionList.add(foundedWishlist);
                            responseObject.addProperty("status", true);
                            responseObject.addProperty("message", "Product added to the wishlist");

                        }
                    }
                }
            }

        }
        // In LoadCartItems and LoadWishlistItems servlets:
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
        response.setContentType("application/json");
        String toJson = gson.toJson(responseObject);
        response.getWriter().write(toJson);
    }

}
