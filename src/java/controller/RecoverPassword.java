package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.User;
import java.io.IOException;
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
@WebServlet(name = "RecoverPassword", urlPatterns = {"/RecoverPassword"})
public class RecoverPassword extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject user = gson.fromJson(request.getReader(), JsonObject.class);

        String email = user.get("email").getAsString();

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        if (email.isEmpty()) {
            responseObject.addProperty("message", "Email can not be empty!");
        } else if (!Util.isEmailValid(email)) {
            responseObject.addProperty("message", "Please enter a valid email");
        } else {
            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session s = sf.openSession();

            Criteria criteria = s.createCriteria(User.class);
            criteria.add(Restrictions.eq("email", email));

            if (criteria.list().isEmpty()) {
                responseObject.addProperty("message", "Not user with this email");
            } else {

                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        String subject = "Core Elements - Reset Your Password";
                        String resetPasswordHtml = "<html>"
                                + "<head>"
                                + "<style>"
                                + "body { font-family: Arial, sans-serif; background-color: #ffffff; margin: 0; padding: 0; }"
                                + ".container { width: 100%; max-width: 600px; margin: auto; background: #ffffff; padding: 20px; border-radius: 5px; box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1); }"
                                + ".header { background: #081828; color: #ffffff; padding: 10px 20px; text-align: center; border-radius: 5px 5px 0 0; }"
                                + ".content { padding: 20px; }"
                                + ".footer { text-align: center; font-size: 12px; color: #777; margin-top: 20px; }"
                                + ".button { display: inline-block; padding: 10px 20px; background: #081828; color: #ffffff; text-decoration: none; border-radius: 5px; }"
                                + "</style>"
                                + "</head>"
                                + "<body>"
                                + "<div class='container'>"
                                + "<div class='header'>"
                                + "<h1>Reset Your Password</h1>"
                                + "</div>"
                                + "<div class='content'>"
                                + "<p>We received a request to reset your password. Click the button below to reset it:</p>"
                                + "<a href='http://localhost:8080/CoreElements/reset-password.html' class='button'>Reset Password</a>"
                                + "<p>If you did not request a password reset, please ignore this email.</p>"
                                + "</div>"
                                + "<div class='footer'>"
                                + "<p>&copy; " + new Date().getYear() + " Core Elements. All rights reserved.</p>"
                                + "</div>"
                                + "</div>"
                                + "</body>"
                                + "</html>";

                        Mail.sendMail(email, subject, resetPasswordHtml);
                    }
                }).start();

                //Session management
                HttpSession ses = request.getSession();
                ses.setAttribute("email", email);
                //Session management

                responseObject.addProperty("status", true);
                responseObject.addProperty("message", "Reset your password");
            }
            s.close();

        }

        String responseText = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(responseText);
    }

}
