package controller;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import hibernate.*;
import java.io.IOException;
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
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "SearchProducts", urlPatterns = {"/SearchProducts"})
public class SearchProducts extends HttpServlet {

    private static final int MAX_RESULT = 12;
    private static final int ACTIVE_ID = 1;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject resposeObject = new JsonObject();
        resposeObject.addProperty("status", false);

        JsonObject requestJsonObject = gson.fromJson(request.getReader(), JsonObject.class);
        System.out.println(requestJsonObject);
        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session s = sf.openSession();

        Criteria c1 = s.createCriteria(Product.class); // get all products for the filtering

        if (requestJsonObject.has("categoryName")) {
            String categoryName = requestJsonObject.get("categoryName").getAsString();

            // get qulity details
            Criteria c2 = s.createCriteria(Category.class);
            c2.add(Restrictions.eq("name", categoryName));
            Category category = (Category) c2.uniqueResult();

            // filter product by using quality
            c1.add(Restrictions.eq("category", category));
        }

        if (requestJsonObject.has("colorName")) {
            String colorName = requestJsonObject.get("colorName").getAsString();
            // get color details
            Criteria c3 = s.createCriteria(Color.class);
            c3.add(Restrictions.eq("value", colorName));
            Color color = (Color) c3.uniqueResult();
            // filter product by using color
            c1.add(Restrictions.eq("color", color));
        }
        
        
        if (requestJsonObject.has("sizeName")) {
            String sizeName = requestJsonObject.get("sizeName").getAsString();
            // get color details
            Criteria c4 = s.createCriteria(Size.class);
            c4.add(Restrictions.eq("value", sizeName));
            Size size = (Size) c4.uniqueResult();
            // filter product by using color
            c1.add(Restrictions.eq("size", size));
        }
        
        if (requestJsonObject.has("brandName")) {
            String brandName = requestJsonObject.get("brandName").getAsString();
            // get color details
            Criteria c5 = s.createCriteria(Brand.class);
            c5.add(Restrictions.eq("name", brandName));
            Brand brand = (Brand) c5.uniqueResult();
            // filter product by using color
            c1.add(Restrictions.eq("brand", brand));
        }

        if (requestJsonObject.has("productTypeName")) {
            String productTypeName = requestJsonObject.get("productTypeName").getAsString();
            // get storage details
            Criteria c6 = s.createCriteria(ProductType.class);
            c6.add(Restrictions.eq("type", productTypeName));
            ProductType productType = (ProductType) c6.uniqueResult();
            // filter product by using storage
            c1.add(Restrictions.eq("productType", productType));
        }

        if (requestJsonObject.has("priceStart") && requestJsonObject.has("priceEnd")) {
            
            double priceStart = requestJsonObject.get("priceStart").getAsDouble();
            double priceEnd = requestJsonObject.get("priceEnd").getAsDouble();
            
            if (priceStart == 0 && priceEnd == 2000) {
                
            }else{
                c1.add(Restrictions.ge("price", priceStart));
            c1.add(Restrictions.le("price", priceEnd));
            }

            
        }

        
        ProductStatus productStatus = (ProductStatus) s.get(ProductStatus.class, SearchProducts.ACTIVE_ID); // get Active product [2 = Active]
        c1.add(Restrictions.eq("productStatus", productStatus));

        resposeObject.addProperty("allProductCount", c1.list().size());

        if (requestJsonObject.has("firstResult")) {
            int firstResult = requestJsonObject.get("firstResult").getAsInt();
            c1.setFirstResult(firstResult);
            c1.setMaxResults(SearchProducts.MAX_RESULT);
        }

        // get filtered product list
        List<Product> productList = c1.list();
        for (Product product : productList) {
            product.setUser(null);
        }
        // hibernate session close
        s.close();

        resposeObject.add("productList", gson.toJsonTree(productList));
        resposeObject.addProperty("status", true);
        response.setContentType("application/json");
        String toJson = gson.toJson(resposeObject);
        response.getWriter().write(toJson);
    }

}
