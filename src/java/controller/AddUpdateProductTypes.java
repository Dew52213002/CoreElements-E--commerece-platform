package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.ProductType;
import java.io.IOException;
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
@WebServlet(name = "AddUpdateProductTypes", urlPatterns = {"/AddUpdateProductTypes"})
public class AddUpdateProductTypes extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject type = gson.fromJson(request.getReader(), JsonObject.class);

        String productType = type.get("productType").getAsString();
        System.out.println(productType);

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        if (productType.isEmpty()) {
            responseObject.addProperty("message", "Enter product type!");
        } else {
            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session s = sf.openSession();

            Criteria criteria = s.createCriteria(ProductType.class);
            criteria.add(Restrictions.eq("type", productType));

            if (!criteria.list().isEmpty()) {
                responseObject.addProperty("message", "Product Type already added!");
            } else {
                ProductType pt = new ProductType();
                pt.setType(productType);

                s.save(pt);
                s.beginTransaction().commit();

                responseObject.addProperty("status", true);
                responseObject.addProperty("message", "Product Added Successfully!");
            }
            s.close();
        }
        String responseText = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(responseText);
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject type = gson.fromJson(request.getReader(), JsonObject.class);

        String productType = type.get("productType").getAsString();
        int productId = type.get("id").getAsInt();
        System.out.println(productType);
        System.out.println(productId);

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        if (productType.isEmpty()) {
            responseObject.addProperty("message", "Select product type!");
        } else {
            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session s = sf.openSession();

                Criteria c1 = s.createCriteria(ProductType.class);
                c1.add(Restrictions.eq("type", productType));
                if (!c1.list().isEmpty()) {
                    responseObject.addProperty("message", "Product Type already added!");
                } else {
                    ProductType pt = new ProductType();
                    pt.setType(productType);
                    pt.setId(productId);

                    s.update(pt);
                    s.beginTransaction().commit();

                    responseObject.addProperty("status", true);
                    responseObject.addProperty("message", "Product updated Successfully!");
                }
                s.close();
            
        }
        String responseText = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(responseText);

    }

}
