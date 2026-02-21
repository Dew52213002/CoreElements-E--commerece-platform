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
@WebServlet(name = "LoadHomeData", urlPatterns = {"/LoadHomeData"})
public class LoadHomeData extends HttpServlet {

    private static final int ACTIVE_STATUS_ID = 1;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session s = sf.openSession();
        
        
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

        Criteria c6 = s.createCriteria(Product.class);
        c6.addOrder(Order.desc("id"));
        
        responseObject.add("brandList", gson.toJsonTree(brandList));
        responseObject.add("categoryList", gson.toJsonTree(categoryList));
        responseObject.add("colorList", gson.toJsonTree(colorList));
        responseObject.add("sizeList", gson.toJsonTree(sizeList));
        responseObject.add("productTypeList", gson.toJsonTree(productTypeList));

        ProductStatus productStatus = (ProductStatus) s.get(ProductStatus.class, LoadHomeData.ACTIVE_STATUS_ID);
        c6.add(Restrictions.eq("productStatus", productStatus));

        c6.setFirstResult(0);
        c6.setMaxResults(8);

        List<Product> productList = c6.list();
        for (Product product : productList) {
            product.setUser(null);
        }

        responseObject.add("productList", gson.toJsonTree(productList));

        responseObject.addProperty("status", true);
        response.setContentType("application/json");
        String toJson = gson.toJson(responseObject);
        response.getWriter().write(toJson);
    }

}
