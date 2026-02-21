package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Cart;
import hibernate.HibernateUtil;
import hibernate.User;
import hibernate.Wishlist;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author DEWMINI
 */
@WebServlet(name = "LoadWishlistItems", urlPatterns = {"/LoadWishlistItems"})
public class LoadWishlistItems extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);
        
        List<Wishlist> wishlistItems = new ArrayList<>();
        boolean hasItems = false;

        User user = (User) request.getSession().getAttribute("user");
        if (user != null) { //DB Cart
            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session s = sf.openSession();
            try {
                Criteria c1 = s.createCriteria(Wishlist.class);
                c1.add(Restrictions.eq("user", user));
                wishlistItems = c1.list();
                hasItems = !wishlistItems.isEmpty();
                
                for (Wishlist wishlist : wishlistItems) {
                    wishlist.getProduct().setUser(null);
                    wishlist.setUser(null);
                }
            } finally {
                s.close();
            }
        } else {//sessionWishlist
            ArrayList<Wishlist> sessionWishlists = (ArrayList<Wishlist>) request.getSession().getAttribute("sessionWishlist");
            if (sessionWishlists != null && !sessionWishlists.isEmpty()) {
                wishlistItems = sessionWishlists;
                hasItems = true;
                
                for (Wishlist sessionWishlist : wishlistItems) {
                    sessionWishlist.getProduct().setUser(null);
                    sessionWishlist.setUser(null);
                }
            }
        }

        if (hasItems) {
            responseObject.addProperty("status", true);
            responseObject.addProperty("message", "Wishlist items successfully loaded");
        } else {
            responseObject.addProperty("message", "Your wishlist is empty...");
        }
        
        // Always include wishlistItems array (empty when no items)
        responseObject.add("wishlistItems", gson.toJsonTree(wishlistItems));
        responseObject.addProperty("status", true); // Always true since we return data
        
        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(responseObject));
    }
    
}
