package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Brand;
import hibernate.HibernateUtil;
import hibernate.ProductType;
import java.io.IOException;
import java.io.PrintWriter;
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
@WebServlet(name = "AddUpdateBrands", urlPatterns = {"/AddUpdateBrands"})
public class AddUpdateBrands extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject brand = gson.fromJson(request.getReader(), JsonObject.class);

        String productBrand = brand.get("productBrand").getAsString();
        System.out.println(productBrand);

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        if (productBrand.isEmpty()) {
            responseObject.addProperty("message", "Enter Brand!");
        } else {
            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session s = sf.openSession();

            Criteria criteria = s.createCriteria(Brand.class);
            criteria.add(Restrictions.eq("name", productBrand));

            if (!criteria.list().isEmpty()) {
                responseObject.addProperty("message", "Brand already added!");
            } else {
                Brand pb = new Brand();
                pb.setName(productBrand);

                s.save(pb);
                s.beginTransaction().commit();

                responseObject.addProperty("status", true);
                responseObject.addProperty("message", "Brand Added Successfully!");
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
        JsonObject brand = gson.fromJson(request.getReader(), JsonObject.class);

        String productBrand = brand.get("productBrand").getAsString();
        int brandId = brand.get("id").getAsInt();
        System.out.println(productBrand);
        System.out.println(brandId);

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        if (productBrand.isEmpty()) {
            responseObject.addProperty("message", "Select Brand!");
        } else {
            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session s = sf.openSession();

                Criteria c1 = s.createCriteria(Brand.class);
                c1.add(Restrictions.eq("name", productBrand));
                if (!c1.list().isEmpty()) {
                    responseObject.addProperty("message", "Brand already added!");
                } else {
                    Brand pb = new Brand();
                    pb.setName(productBrand);
                    pb.setId(brandId);

                    s.update(pb);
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
