package controller;

import hibernate.Cart;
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
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author Acer
 */
@WebServlet(name = "CheckSessionWishlist", urlPatterns = {"/CheckSessionWishlist"})
public class CheckSessionWishlist extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = (User ) request.getSession().getAttribute("user");
        if (user != null) {
            ArrayList<Wishlist> sessionWishlists = (ArrayList<Wishlist>) request.getSession().getAttribute("sessionWishlist");
            if (sessionWishlists != null) {
                SessionFactory sf = HibernateUtil.getSessionFactory();
                Session s = sf.openSession();
                Transaction tr = s.beginTransaction();

                Criteria c1 = s.createCriteria(Wishlist.class);
                c1.add(Restrictions.eq("user", user));
                for (Wishlist sessionWishlist : sessionWishlists) {
                    Product product = (Product) s.get(Product.class, sessionWishlist.getProduct().getId());

                    c1.add(Restrictions.eq("product", sessionWishlist.getProduct()));
                    if (c1.list().isEmpty()) { // product not available in same product id
                        sessionWishlist.setUser (user); // HttpSession User
                        s.save(sessionWishlist);
                    } else {
                        Cart dbCart = (Cart) c1.uniqueResult();
                            
                            dbCart.setUser (user);
                            s.update(dbCart);
                        
                    }
                }
                tr.commit();
                request.getSession().setAttribute("sessionWishlist", null); // Clear session cart after transfer
            }
        }
    }
    
}
