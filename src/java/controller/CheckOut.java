/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Address;
import hibernate.Cart;
import hibernate.DeliveryType;
import hibernate.HibernateUtil;
import hibernate.OrderItem;
import hibernate.OrderStatus;
import hibernate.Orders;
import hibernate.Product;
import hibernate.User;
import java.io.IOException;
import java.text.DecimalFormat;
import java.util.Date;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.PayHere;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author Dilhara
 */
@WebServlet(name = "CheckOut", urlPatterns = {"/CheckOut"})
public class CheckOut extends HttpServlet {

    private static final int SELECTOR_DEFAULT_VALUE = 0;
    private static final int ORDER_PENDING = 1;
    private static final int ALL_ISTAND_DELIVERY = 1;
    private static final int RATING_DEFAULT_VALUE = 0;

    @Override
protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    Gson gson = new Gson();
    JsonObject requJsonObject = gson.fromJson(request.getReader(), JsonObject.class);

    int selectedAddressId = requJsonObject.get("selectedAddressId").getAsInt();
    System.out.println(selectedAddressId);

    SessionFactory sf = HibernateUtil.getSessionFactory();
    Session s = sf.openSession();
    Transaction tr = s.beginTransaction();

    JsonObject responseObject = new JsonObject();
    responseObject.addProperty("status", false);
    User user = (User ) request.getSession().getAttribute("user");
    
    if (user == null) {
        responseObject.addProperty("message", "Session expired! Please log in again");
    } else {
        if (selectedAddressId == 0) {
            responseObject.addProperty("message", "Please select an address");
        } else {
            Criteria c1 = s.createCriteria(Address.class);
            c1.add(Restrictions.eq("user", user));
            c1.add(Restrictions.eq("id", selectedAddressId));
            if (c1.list().isEmpty()) {
                responseObject.addProperty("message", "Your current address is not found. Please add a new address");
            } else {
                // Retrieve the address object
                Address address = (Address) c1.list().get(0);
                
                // Store the selected address ID in the session
                request.getSession().setAttribute("selectedAddressId", selectedAddressId);
                
                // Optionally, you can also store the address object itself
                request.getSession().setAttribute("selectedAddress", address);
                
                // Proceed with the checkout process
                processCheckout(s, tr, user, address, responseObject);
            }
        }
    }

    response.setContentType("application/json");
    String toJson = gson.toJson(responseObject);
    response.getWriter().write(toJson);
}




    

    private void processCheckout(Session s, Transaction tr, User user, Address address, JsonObject responseObject) {
    try {
        Orders orders = new Orders();
        orders.setAddress(address);
        orders.setCreated_at(new Date());
        orders.setUser (user);

        int orderId = (int) s.save(orders);
        System.out.println(orders);
        
        Criteria c1 = s.createCriteria(Cart.class);
        c1.add(Restrictions.eq("user", user));
        List<Cart> cartList = c1.list();

        OrderStatus orderStatus = (OrderStatus) s.get(OrderStatus.class, CheckOut.ORDER_PENDING);
        DeliveryType allIslandDelivery = (DeliveryType) s.get(DeliveryType.class, CheckOut.ALL_ISTAND_DELIVERY);

        double amount = 0;
        String items = "";

        for (Cart cart : cartList) {
            amount += cart.getQty() * cart.getProduct().getPrice();
            OrderItem orderItems = new OrderItem();

//            amount += cart.getQty() * allIslandDelivery.getPrice();
//            System.out.println(amount);
//            items += cart.getProduct().getTitle() + " x " + cart.getQty() + ", ";

           if (address.getCity().getName().equalsIgnoreCase("Colombo")) { // within colombo
                    amount += 500;
                    orderItems.setDeliveryType(allIslandDelivery);
                } else {// out of colombo
                    amount += 500;
                    orderItems.setDeliveryType(allIslandDelivery);
                }
               
                items += cart.getProduct().getTitle() + " x " + cart.getQty() + ", ";
            
            
            Product product = cart.getProduct();
            orderItems.setOrderStatus(orderStatus);
            orderItems.setOrders(orders);
            orderItems.setProduct(product);
            orderItems.setQty(cart.getQty());

            s.save(orderItems);

            product.setQty(product.getQty() - cart.getQty());
            s.update(product);

            s.delete(cart);
        }

        tr.commit();

        // PayHere process
        String merahantID = "1227086";
        String merchantSecret = "MTAxMTU4NDEyODE3MTk5NTExNzk3MTM4MDIzNzgzMDQ0ODk3NTE3"; 
        String orderID = "#000" + orderId;
        String currency = "LKR";
        String formattedAmount = new DecimalFormat("0.00").format(amount);
        String merchantSecretMD5 = PayHere.generateMD5(merchantSecret);

        String hash = PayHere.generateMD5(merahantID + orderID + formattedAmount + currency + merchantSecretMD5);

        JsonObject payHereJson = new JsonObject();
        payHereJson.addProperty("sandbox", true);
        payHereJson.addProperty("merchant_id", merahantID);
        payHereJson.addProperty("return_url", "");
        payHereJson.addProperty("cancel_url", "");
        payHereJson.addProperty("notify_url", "https://55954bec92ee.ngrok-free.app/CoreElements/VerifyPayments");
        payHereJson.addProperty("order_id", orderID);
        payHereJson.addProperty("items", items);
        payHereJson.addProperty("amount", formattedAmount);
        payHereJson.addProperty("currency", currency);
        payHereJson.addProperty("hash", hash);
        payHereJson.addProperty("first_name", user.getFirst_name());
        payHereJson.addProperty("last_name", user.getLast_name());
        payHereJson.addProperty("email", user.getEmail());
        payHereJson.addProperty("phone", address.getMobile());
        payHereJson.addProperty("address", address.getLineOne() + ", " + address.getLineTwo());
        payHereJson.addProperty("city", address.getCity().getName());
        payHereJson.addProperty("country", "Sri Lanka");

        responseObject.addProperty("status", true);
        responseObject.addProperty("message", "Checkout completed");
        responseObject.add("payhereJson", new Gson().toJsonTree(payHereJson));

    } catch (Exception e) {
        tr.rollback();
        e.printStackTrace(); // Log the exception for debugging
        responseObject.addProperty("message", "An error occurred during checkout. Please try again.");
    }
}

}
