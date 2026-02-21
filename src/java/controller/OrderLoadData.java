package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.OrderItem;
import hibernate.Orders;
import hibernate.User;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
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
@WebServlet(name = "OrderLoadData", urlPatterns = {"/OrderLoadData"})
public class OrderLoadData extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        User user = (User) request.getSession().getAttribute("user");
        if (user != null) {
            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session s = sf.openSession();

            Criteria c1 = s.createCriteria(Orders.class);
            c1.add(Restrictions.eq("user", user));
            List<Orders> orderList = c1.list();

            if (!orderList.isEmpty()) {
                List<JsonObject> ordersJsonList = new ArrayList<>();

                for (Orders order : orderList) {
                    Criteria c2 = s.createCriteria(OrderItem.class);
                    c2.add(Restrictions.eq("orders", order));
                    List<OrderItem> items = c2.list();

                    if (!items.isEmpty()) {
                        // Remove circular reference for JSON
                        for (OrderItem oi : items) {
                            oi.getProduct().setUser(null);
                        }

                        int totalQty = 0;
                        double totalPrice = 0.0;
                        String status = items.get(0).getOrderStatus() != null
                                ? items.get(0).getOrderStatus().getValue()
                                : "Unknown";

                        for (OrderItem item : items) {
                            totalQty += item.getQty();
                            totalPrice += item.getProduct().getPrice() * item.getQty();
                        }

                        JsonObject orderJson = new JsonObject();
                        orderJson.addProperty("orderCode", "ORD" + order.getId());
                        orderJson.addProperty("date", order.getCreated_at().toString());
                        orderJson.addProperty("item", items.get(0).getProduct().getTitle()
                                + (items.size() > 1 ? " +" + (items.size() - 1) + " more" : ""));
                        orderJson.addProperty("qty", totalQty);
                        orderJson.addProperty("total", String.format("%.2f", totalPrice));
                        orderJson.addProperty("status", status);

                        ordersJsonList.add(orderJson);
                    }
                }

                responseObject.addProperty("status", true);
                responseObject.addProperty("message", "Orders successfully loaded");
                responseObject.add("orderItems", gson.toJsonTree(ordersJsonList));
            } else {
                responseObject.addProperty("message", "You haven't placed any orders yet");
            }

            s.close();
        } else {
            responseObject.addProperty("message", "User not logged in");
        }
        response.getWriter().write(gson.toJson(responseObject));
    }

}
