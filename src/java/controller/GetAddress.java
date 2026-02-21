package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Address;
import hibernate.HibernateUtil;
import hibernate.User;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import static model.Util.isInteger;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author DEWMINI
 */
@WebServlet(name = "GetAddress", urlPatterns = {"/GetAddress"})
public class GetAddress extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        
        HttpSession ses = request.getSession(false);
        if (ses != null && ses.getAttribute("user") != null) {
            User user = (User ) ses.getAttribute("user");
            JsonObject responseObject = new JsonObject();

            Gson gson = new Gson();
            SessionFactory sf = HibernateUtil.getSessionFactory();
            Session s = sf.openSession();
            try {
                Criteria c = s.createCriteria(Address.class);
                c.add(Restrictions.eq("user", user));
                String id = request.getParameter("id");
                if (isInteger(id)) {
                    c.add(Restrictions.eq("id", Integer.parseInt(id)));
                }
                List<Address> addressList = c.list();
                if (!addressList.isEmpty()) {
                    Address address = addressList.get(0); // Get the first address
                    responseObject.add("address", gson.toJsonTree(address));
                    responseObject.addProperty("status", true);
                } else {
                    responseObject.addProperty("status", false);
                    responseObject.addProperty("message", "Address not found.");
                }
            } finally {
                s.close();
            }

            response.setContentType("application/json");
            response.getWriter().write(gson.toJson(responseObject));
        }
    }
}
