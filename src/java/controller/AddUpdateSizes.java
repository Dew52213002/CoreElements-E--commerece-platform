package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.ProductType;
import hibernate.Size;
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
@WebServlet(name = "AddUpdateSizes", urlPatterns = {"/AddUpdateSizes"})
public class AddUpdateSizes extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject size = gson.fromJson(request.getReader(), JsonObject.class);

        String productSize = size.get("productSize").getAsString();
        System.out.println(productSize);

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        if (productSize.isEmpty()) {
            responseObject.addProperty("message", "Enter Size!");
        } else {
            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session s = sf.openSession();

            Criteria criteria = s.createCriteria(Size.class);
            criteria.add(Restrictions.eq("value", productSize));

            if (!criteria.list().isEmpty()) {
                responseObject.addProperty("message", "Product Size already added!");
            } else {
                Size ps = new Size();
                ps.setValue(productSize);

                s.save(ps);
                s.beginTransaction().commit();

                responseObject.addProperty("status", true);
                responseObject.addProperty("message", "Size Added Successfully!");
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
        JsonObject size = gson.fromJson(request.getReader(), JsonObject.class);

        String productSize = size.get("productSize").getAsString();
        int sizeId = size.get("id").getAsInt();
        System.out.println(productSize);
        System.out.println(sizeId);

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        if (productSize.isEmpty()) {
            responseObject.addProperty("message", "Select size!");
        } else {
            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session s = sf.openSession();

                Criteria c1 = s.createCriteria(Size.class);
                c1.add(Restrictions.eq("value", productSize));
                if (!c1.list().isEmpty()) {
                    responseObject.addProperty("message", "Size added already!");
                } else {
                    Size ps = new Size();
                    ps.setValue(productSize);
                    ps.setId(sizeId);

                    s.update(ps);
                    s.beginTransaction().commit();

                    responseObject.addProperty("status", true);
                    responseObject.addProperty("message", "Size updated Successfully!");
                }
                s.close();
            
        }
        String responseText = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(responseText);

    }
}
