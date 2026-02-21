package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Brand;
import hibernate.Category;
import hibernate.Color;
import hibernate.HibernateUtil;
import hibernate.Product;
import hibernate.ProductStatus;
import hibernate.ProductType;
import hibernate.Size;
import java.io.IOException;
import java.io.PrintWriter;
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

/**
 *
 * @author DEWMINI
 */
@WebServlet(name = "LoadSearchData", urlPatterns = {"/LoadSearchData"})
public class LoadSearchData extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);
        
        Gson gson = new Gson();
        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session s = sf.openSession();

        try {
            // Get pagination parameters
            String firstResultParam = request.getParameter("firstResult");
            String pageSizeParam = request.getParameter("pageSize");
            
            int firstResult = 0;
            int pageSize = 9;
            
            if (firstResultParam != null && !firstResultParam.isEmpty()) {
                try {
                    firstResult = Integer.parseInt(firstResultParam);
                } catch (NumberFormatException e) {
                    firstResult = 0;
                }
            }
            
            if (pageSizeParam != null && !pageSizeParam.isEmpty()) {
                try {
                    pageSize = Integer.parseInt(pageSizeParam);
                    if (pageSize <= 0) pageSize = 9; // Default to 6 if invalid
                } catch (NumberFormatException e) {
                    pageSize = 9;
                }
            }

            //search-brands
            Criteria c1 = s.createCriteria(Brand.class);
            List<Brand> brandList = c1.list();

            //get-models
            Criteria c2 = s.createCriteria(Category.class);
            List<Category> categoryList = c2.list();
            //get-models-end

            //get-colors
            Criteria c3 = s.createCriteria(Color.class);
            List<Color> colorList = c3.list();
            //get-colors-end

            //get-storage
            Criteria c4 = s.createCriteria(Size.class);
            List<Size> sizeList = c4.list();
            //get-storage-end

            //get-quality
            Criteria c5 = s.createCriteria(ProductType.class);
            List<ProductType> productTypeList = c5.list();
            //get-quality-end
            
            ProductStatus productStatus = (ProductStatus) s.get(ProductStatus.class, 1);
            
            //load-product-data
            Criteria c6 = s.createCriteria(Product.class);
            c6.addOrder(Order.desc("id"));
            c6.add(Restrictions.eq("productStatus", productStatus));
            
            // Get total count for pagination
            int totalCount = c6.list().size();
            responseObject.addProperty("allProductCount", totalCount);
            responseObject.addProperty("totalCount", totalCount); // Add totalCount for frontend pagination
            
            // Apply pagination
            c6.setFirstResult(firstResult);
            c6.setMaxResults(pageSize);

            List<Product> productList = c6.list();
            for (Product product : productList) {
                product.setUser(null);
            }
            //load-product-data-end

            responseObject.add("brandList", gson.toJsonTree(brandList));
            responseObject.add("categoryList", gson.toJsonTree(categoryList));
            responseObject.add("colorList", gson.toJsonTree(colorList));
            responseObject.add("sizeList", gson.toJsonTree(sizeList));
            responseObject.add("productTypeList", gson.toJsonTree(productTypeList));
            
            responseObject.add("productList", gson.toJsonTree(productList));
            responseObject.addProperty("status", true);
            
            System.out.println("LoadSearchData - firstResult: " + firstResult + ", pageSize: " + pageSize + ", totalCount: " + totalCount);
            
        } catch (Exception e) {
            e.printStackTrace();
            responseObject.addProperty("status", false);
            responseObject.addProperty("message", "Server error occurred");
        } finally {
            String toJson = gson.toJson(responseObject);
            response.setContentType("application/json");
            response.getWriter().write(toJson);
            s.close();
        }
    }
}