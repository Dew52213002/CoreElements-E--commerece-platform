package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Address;
import hibernate.City;
import hibernate.HibernateUtil;
import hibernate.User;
import java.io.IOException;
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
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "UpdateAddress", urlPatterns = {"/UpdateAddress"})
public class UpdateAddress extends HttpServlet {

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject addressData = gson.fromJson(request.getReader(), JsonObject.class);

        // Extract all fields including address ID
        int addressId = addressData.get("id").getAsInt();
        String firstName = addressData.get("firstName").getAsString();
        String lastName = addressData.get("lastName").getAsString();
        String mobile = addressData.get("mobile").getAsString();
        String lineOne = addressData.get("lineOne").getAsString();
        String lineTwo = addressData.get("lineTwo").getAsString();
        String postalCode = addressData.get("postalCode").getAsString();
        int cityId = addressData.get("cityId").getAsInt();
        boolean isDefault = addressData.get("isDefault").getAsBoolean();

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        // Validation
        if (firstName.isEmpty()) {
            responseObject.addProperty("message", "First Name cannot be empty!");
        } else if (lastName.isEmpty()) {
            responseObject.addProperty("message", "Last Name cannot be empty!");
        } else if (mobile.isEmpty()) {
            responseObject.addProperty("message", "Mobile cannot be empty!");
        } else if (!Util.isMobileValid(mobile)) {
            responseObject.addProperty("message", "Enter a valid mobile!");
        } else if (lineOne.isEmpty()) {
            responseObject.addProperty("message", "Enter address line one");
        } else if (lineTwo.isEmpty()) {
            responseObject.addProperty("message", "Enter address line two");
        } else if (cityId == 0) {
            responseObject.addProperty("message", "Select a city");
        } else if (postalCode.isEmpty()) {
            responseObject.addProperty("message", "Enter your postal code");
        } else if (!Util.isCodeValid(postalCode)) {
            responseObject.addProperty("message", "Enter a correct postal code");
        } else {
            HttpSession ses = request.getSession();
            if (ses.getAttribute("user") != null) {
                User u = (User) ses.getAttribute("user"); // Get session user
                SessionFactory sf = HibernateUtil.getSessionFactory();
                Session s = sf.openSession();

                Address existingAddress = (Address) s.get(Address.class, addressId);

                // Verify ownership
                if (existingAddress == null || existingAddress.getUser().getId() != u.getId()) {
                    responseObject.addProperty("message", "Address not found or access denied");
                } else {
                    // Reset other defaults if needed
                    if (isDefault) {
                        Criteria c1 = s.createCriteria(Address.class);
                        c1.add(Restrictions.eq("user", u));
                        List<Address> existingAddresses = c1.list();
                        for (Address address : existingAddresses) {
                            address.setIsDefault(false);
                            s.update(address); // Update each address
                        }
                    }

                    // Update address fields
                    existingAddress.setFirst_name(firstName);
                    existingAddress.setLast_name(lastName);
                    existingAddress.setMobile(mobile);
                    existingAddress.setLineOne(lineOne);
                    existingAddress.setLineTwo(lineTwo);
                    existingAddress.setPostalCode(postalCode);
                    existingAddress.setIsDefault(isDefault);

                    // Set city
                    City city = (City) s.get(City.class, cityId);
                    existingAddress.setCity(city);

                    s.update(existingAddress);
                    s.beginTransaction().commit();
                    responseObject.addProperty("status", true);
                    responseObject.addProperty("message", "Address updated successfully!");
                    s.close();
                }

            }
        }
        String toJson = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(toJson);
    }
}
