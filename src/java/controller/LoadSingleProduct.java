package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Brand;
import hibernate.Category;
import hibernate.HibernateUtil;
import hibernate.Product;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author DEWMINI
 */
@WebServlet(name = "LoadSingleProduct", urlPatterns = {"/LoadSingleProduct"})
public class LoadSingleProduct extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);
        String productId = request.getParameter("id");

        if (Util.isInteger(productId)) {
            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session s = sf.openSession();

            try {
                Product product = (Product) s.get(Product.class, Integer.valueOf(productId));
                if (product != null && product.getProductStatus().getValue().equals("Available")) {
                    product.getUser().setEmail(null);
                    product.getUser().setFirst_name(null);
                    product.getUser().setLast_name(null);
                    product.getUser().setPassword(null);
                    product.getUser().setVerification(null);
                    product.getUser().setId(-1);
                    product.getUser().setCreated_at(null);

                    // similer-product-data
                    // similer-product-data
                    Criteria c = s.createCriteria(Product.class, "p");
// Join with model and brand
                    c.createAlias("p.category", "category");
                    c.createAlias("brand", "brand");
// Add restrictions
                    c.add(Restrictions.eq("brand.id", product.getBrand().getId())); // Same brand
                    c.add(Restrictions.eq("category.id", product.getCategory().getId()));
                    c.add(Restrictions.ne("p.id", product.getId())); // Exclude current product

                    c.setMaxResults(8);

                    List<Product> productList = c.list();

                    for (Product pr : productList) {
                        pr.getUser().setEmail(null);
                        pr.getUser().setPassword(null);
                        pr.getUser().setVerification(null);
                        pr.getUser().setId(-1);
                        pr.getUser().setCreated_at(null);
                    }

                    // similer-product-data-end
                    responseObject.add("product", gson.toJsonTree(product));
                    responseObject.add("productList", gson.toJsonTree(productList));
                    responseObject.addProperty("status", true);
                } else {
                    responseObject.addProperty("message", "Product Not Found!");
                }

                responseObject.add("product", gson.toJsonTree(product));
                responseObject.addProperty("status", true);
            } catch (Exception e) {
                responseObject.addProperty("message", "Product Not Found!");
            } finally {
                s.close(); // Ensure the session is closed
            }

        } else {
            responseObject.addProperty("message", "Invalid Product ID!");
        }
        response.setContentType("application/json");
        String toJson = gson.toJson(responseObject);
        response.getWriter().write(toJson);
    }

}
