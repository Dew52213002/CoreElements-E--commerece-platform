package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Address;
import hibernate.City;
import hibernate.HibernateUtil;
import hibernate.User;
import hibernate.UserStatus;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Date;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Mail;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author DEWMINI
 */
@WebServlet(name = "ResetPassword", urlPatterns = {"/ResetPassword"})
public class ResetPassword extends HttpServlet {

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject userPassword = gson.fromJson(request.getReader(), JsonObject.class);

        String newPassword = userPassword.get("newPassword").getAsString();
        String confirmPassword = userPassword.get("confirmPassword").getAsString();

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        if (newPassword.isEmpty()) {
            responseObject.addProperty("message", "Enter new password");
        } else if (!Util.isPasswordValid(newPassword)) {
            responseObject.addProperty("message", "The password must contains at least uppercase, lowercase,"
                    + " number, special character and to be minimum eight characters long!");
        } else if (confirmPassword.isEmpty()) {
            responseObject.addProperty("message", "Enter cinfirm password");
        } else if (!Util.isPasswordValid(confirmPassword)) {
            responseObject.addProperty("message", "The password must contains at least uppercase, lowercase,"
                    + " number, special character and to be minimum eight characters long!");
        } else if (!confirmPassword.equals(newPassword)) {
            responseObject.addProperty("message", "Comfirmed password does not matching entered new password!");
        } else {
            HttpSession ses = request.getSession();
            String email = (String) ses.getAttribute("email");
            if (email == null || email.isEmpty()) {
                responseObject.addProperty("message", "Session expired. Please restart password reset process.");
            } else {

                SessionFactory sf = HibernateUtil.getSessionFactory();
                Session s = sf.openSession();

                Criteria c = s.createCriteria(User.class);
                c.add(Restrictions.eq("email", email));//session user email
                User user = (User) c.uniqueResult();
                if (user == null) {
                    responseObject.addProperty("message", "User not found");
                } else {
                    // Update password
                    user.setPassword(newPassword); // Should hash this in production!
                    s.update(user);
                    s.beginTransaction().commit();
                    
                    ses.setAttribute("user", user);

                    responseObject.addProperty("status", true);
                    responseObject.addProperty("message", "Password reset successfully!");
                }
            }
        }
        String toJson = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(toJson);
    }

}
