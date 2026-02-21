package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Email;
import hibernate.HibernateUtil;
import hibernate.User;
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
@WebServlet(name = "SaveEmail", urlPatterns = {"/SaveEmail"})
public class SaveEmail extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject email = gson.fromJson(request.getReader(), JsonObject.class);

        String emailFooter = email.get("emailFooter").getAsString();
        System.out.println(emailFooter);
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        if (emailFooter.isEmpty()) {
            responseObject.addProperty("message", "Enter your email!");
        } else {
            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session s = sf.openSession();

            Criteria criteria = s.createCriteria(Email.class);
            criteria.add(Restrictions.eq("email", emailFooter));
            if (!criteria.list().isEmpty()) {
                responseObject.addProperty("message", "You Already subscribed!");
            } else {
                Email e = new Email();
                e.setEmail(emailFooter);
                System.out.println(e);
                s.save(e);
                s.beginTransaction().commit();

                responseObject.addProperty("status", true);
                responseObject.addProperty("message", "Successfully Subscribed!");
            }
            s.close();
        }

        String responseText = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(responseText);
    }

}
