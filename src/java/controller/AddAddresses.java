package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Address;
import hibernate.City;
import hibernate.HibernateUtil;
import hibernate.User;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author DEWMINI
 */
@WebServlet(name = "AddAddresses", urlPatterns = {"/AddAddresses"})
public class AddAddresses extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject addressData = gson.fromJson(request.getReader(), JsonObject.class);

        String firstName = addressData.get("firstName").getAsString();
        String lastName = addressData.get("lastName").getAsString();
        String mobile = addressData.get("mobile").getAsString();
        String lineOne = addressData.get("lineOne").getAsString();
        String lineTwo = addressData.get("lineTwo").getAsString();
        String postalCode = addressData.get("postalCode").getAsString();
        int cityId = addressData.get("cityId").getAsInt();
        Boolean isDefault = addressData.get("isDefault").getAsBoolean();

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        if (firstName.isEmpty()) {
            responseObject.addProperty("message", "First Name can not be empty!");
        } else if (lastName.isEmpty()) {
            responseObject.addProperty("message", "Last Name can not be empty!");
        } else if (mobile.isEmpty()) {
            responseObject.addProperty("message", "Mobile can not be empty!");
        } else if (!Util.isMobileValid(mobile)) {
            responseObject.addProperty("message", "Enter valid mobile!");
        } else if (lineOne.isEmpty()) {
            responseObject.addProperty("message", "Enter address line one");
        } else if (lineTwo.isEmpty()) {
            responseObject.addProperty("message", "Enter address line two");
        } else if (cityId == 0) {
            responseObject.addProperty("message", "Select a city");
        } else if (postalCode.isEmpty()) {
            responseObject.addProperty("message", "Enter your postal code");
        } else if (!Util.isCodeValid(postalCode)) {
            responseObject.addProperty("message", "Enter correct postal code");
        } else {
            HttpSession ses = request.getSession();

            if (ses.getAttribute("user") != null) {
                User u = (User ) ses.getAttribute("user"); // get session user
                SessionFactory sf = HibernateUtil.getSessionFactory();
                Session s = sf.openSession();
                s.beginTransaction(); // Start transaction

                User dbUser  = (User ) s.get(User.class, u.getId());

                // If the new address is set as default, update existing addresses
                if (isDefault) {
                    // Set all other addresses to not default
                    Criteria c1 = s.createCriteria(Address.class);
                    c1.add(Restrictions.eq("user", dbUser ));
                    List<Address> existingAddresses = c1.list();
                    for (Address address : existingAddresses) {
                        address.setIsDefault(false);
                        s.update(address); // Update each address
                    }
                }

                // Check if the address already exists
                Criteria c2 = s.createCriteria(Address.class);
                c2.add(Restrictions.eq("user", dbUser ));
                c2.add(Restrictions.eq("first_name", firstName));
                c2.add(Restrictions.eq("last_name", lastName));
                c2.add(Restrictions.eq("mobile", mobile));
                c2.add(Restrictions.eq("lineOne", lineOne));
                c2.add(Restrictions.eq("lineTwo", lineTwo));
                c2.add(Restrictions.eq("postalCode", postalCode));
                City city = (City) s.get(City.class, cityId);
                c2.add(Restrictions.eq("city", city));

                if (!c2.list().isEmpty()) {
                    responseObject.addProperty("message", "Address already added");
                } else {
                    // Create and save the new address
                    Address address = new Address();
                    address.setFirst_name(firstName);
                    address.setLast_name(lastName);
                    address.setMobile(mobile);
                    address.setLineOne(lineOne);
                    address.setLineTwo(lineTwo);
                    address.setCity(city);
                    address.setPostalCode(postalCode);
                    address.setIsDefault(isDefault);
                    address.setUser (dbUser );

                    s.save(address);
                    responseObject.addProperty("status", true);
                    responseObject.addProperty("message", "Address added successfully!");
                }
                s.getTransaction().commit(); // Commit transaction
                s.close(); // Close session
            }
        }
        String toJson = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(toJson);
    }
}
