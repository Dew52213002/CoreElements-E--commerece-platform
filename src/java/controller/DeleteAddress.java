package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Address;
import hibernate.HibernateUtil;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

/**
 *
 * @author DEWMINI
 */
@WebServlet(name = "DeleteAddress", urlPatterns = {"/DeleteAddress"})
public class DeleteAddress extends HttpServlet {

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        int addressId = Integer.parseInt(request.getParameter("id"));
Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session session = sf.openSession();
        try {
            session.beginTransaction();
            Address address = (Address) session.get(Address.class, addressId);
            if (address != null) {
                session.delete(address);
                session.getTransaction().commit();
                response.setContentType("application/json");
                responseObject.addProperty("status", true);
                responseObject.addProperty("message", "Address deleted successfully!");
            } else {
                response.setContentType("application/json");
                responseObject.addProperty("status", true);
                responseObject.addProperty("message", "Address not found!");
            }
        } catch (Exception e) {
            if (session.getTransaction() != null) {
                session.getTransaction().rollback();
            }
            response.setContentType("application/json");
            responseObject.addProperty("status", true);
            responseObject.addProperty("message", "Error deleting address!");
        } finally {
            session.close();
        }
        String toJson = gson.toJson(responseObject);
        response.getWriter().write(toJson);
    }

}
