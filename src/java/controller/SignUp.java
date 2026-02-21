package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.User;
import hibernate.UserStatus;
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
@WebServlet(name = "SignUp", urlPatterns = {"/SignUp"})
public class SignUp extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject user = gson.fromJson(request.getReader(), JsonObject.class);

        String firstName = user.get("firstName").getAsString();
        String lastName = user.get("lastName").getAsString();
        final String email = user.get("email").getAsString();
        String password = user.get("password").getAsString();

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        if (firstName.isEmpty()) {
            responseObject.addProperty("message", "First name can not be empty!");
        } else if (lastName.isEmpty()) {
            responseObject.addProperty("message", "Last name can not be empty!");
        } else if (email.isEmpty()) {
            responseObject.addProperty("message", "Email can not be empty!");
        } else if (!Util.isEmailValid(email)) {
            responseObject.addProperty("message", "Please enter a valid email");
        } else if (password.isEmpty()) {
            responseObject.addProperty("message", "Password can not be empty");
        } else if (!Util.isPasswordValid(password)) {
            responseObject.addProperty("message", "The password must contains at least uppercase, lowercase,"
                    + " number, special character and to be minimum 8 characters long!");
        } else {
            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session s = sf.openSession();

            Criteria criteria = s.createCriteria(User.class);
            criteria.add(Restrictions.eq("email", email));

            if (!criteria.list().isEmpty()) {
                responseObject.addProperty("message", "User with this email already exists!");
            } else {
                UserStatus us = new UserStatus();
                us.setId(2);

                User u = new User();
                u.setFirst_name(firstName);
                u.setLast_name(lastName);
                u.setEmail(email);
                u.setPassword(password);

                final String verificationCode = Util.generateCode();
                u.setVerification(verificationCode);

                u.setCreated_at(new Date());
                u.setUserStatus(us);

                s.save(u);
                s.beginTransaction().commit();

                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        String subject = "Core Elements - Verification";
                        String verificationHtml = "<html>"
                                + "<head>"
                                + "<style>"
                                + "body { font-family: Arial, sans-serif; background-color: #ffffff; margin: 0; padding: 0; }"
                                + ".container { width: 100%; max-width: 600px; margin: auto; background: #ffffff; padding: 20px; border-radius: 5px; box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1); }"
                                + ".header { background: #081828; color: #ffffff; padding: 10px 20px; text-align: center; border-radius: 5px 5px 0 0; }"
                                + ".content { padding: 20px; }"
                                + ".footer { text-align: center; font-size: 12px; color: #081828; margin-top: 20px; }"
                                + ".button { display: inline-block; padding: 10px 20px; background: #28a745; color: #ffffff; text-decoration: none; border-radius: 5px; }"
                                + "</style>"
                                + "</head>"
                                + "<body>"
                                + "<div class='container'>"
                                + "<div class='header'>"
                                + "<h1>Verify Your Email</h1>"
                                + "</div>"
                                + "<div class='content'>"
                                + "<p>Thank you for registering with Core Elements. Please verify your email address using the code below:</p>"
                                + "<h2 style='color: #007bff;'>" + verificationCode + "</h2>"
                                + "<p>If you did not create an account, no further action is required.</p>"
                                + "<a href='#' class='button'>Verify Email</a>"
                                + "</div>"
                                + "<div class='footer'>"
                                + "<p>&copy; " + new Date().getYear() + " Core Elements. All rights reserved.</p>"
                                + "</div>"
                                + "</div>"
                                + "</body>"
                                + "</html>";

                        Mail.sendMail(email, subject, verificationHtml);
                    }
                }).start();

                //Session management
                HttpSession ses = request.getSession();
                ses.setAttribute("email", email);
                //Session management

                responseObject.addProperty("status", true);
                responseObject.addProperty("message", "Registration success.please check your email for the verification code.");
            }
            s.close();

        }

        String responseText = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(responseText);
    }

}
