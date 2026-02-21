package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Color;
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
@WebServlet(name = "AddUpdateColors", urlPatterns = {"/AddUpdateColors"})
public class AddUpdateColors extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject color = gson.fromJson(request.getReader(), JsonObject.class);

        String productColor = color.get("productColor").getAsString();
        System.out.println(productColor);

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        if (productColor.isEmpty()) {
            responseObject.addProperty("message2", "Enter Color!");
        } else {
            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session s = sf.openSession();

            Criteria criteria = s.createCriteria(Color.class);
            criteria.add(Restrictions.eq("value", productColor));

            if (!criteria.list().isEmpty()) {
                responseObject.addProperty("message2", "Color already added!");
            } else {
                Color pc = new Color();
                pc.setValue(productColor);

                s.save(pc);
                s.beginTransaction().commit();

                responseObject.addProperty("status", true);
                responseObject.addProperty("message2", "Color Added Successfully!");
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
        JsonObject color = gson.fromJson(request.getReader(), JsonObject.class);

        String productColor = color.get("productColor").getAsString();
        int colorId = color.get("id").getAsInt();
        System.out.println(productColor);
        System.out.println(colorId);

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        if (productColor.isEmpty()) {
            responseObject.addProperty("message2", "Select product type!");
        } else {
            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session s = sf.openSession();

                    Criteria c1 = s.createCriteria(Color.class);
                c1.add(Restrictions.eq("value", productColor));
                if (!c1.list().isEmpty()) {
                    responseObject.addProperty("message2", "Product Type already added!");
                } else {
                    Color pc = new Color();
                    pc.setValue(productColor);
                    pc.setId(colorId);

                    s.update(pc);
                    s.beginTransaction().commit();

                    responseObject.addProperty("status", true);
                    responseObject.addProperty("message2", "Product updated Successfully!");
                }
                s.close();
            
        }
        String responseText = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(responseText);

    }
}
