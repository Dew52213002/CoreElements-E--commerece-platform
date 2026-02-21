package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Brand;
import hibernate.Category;
import hibernate.Color;
import hibernate.HibernateUtil;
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

/**
 *
 * @author DEWMINI
 */
@WebServlet(name = "LoadProductData", urlPatterns = {"/LoadProductData"})
public class LoadProductData extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session s = sf.openSession();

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
        
        Criteria c6 = s.createCriteria(ProductStatus.class);
        List<ProductStatus> productStatusList = c6.list();
        //get-quality-end

        Gson gson = new Gson();

        responseObject.add("brandList", gson.toJsonTree(brandList));
        responseObject.add("categoryList", gson.toJsonTree(categoryList));
        responseObject.add("colorList", gson.toJsonTree(colorList));
        responseObject.add("sizeList", gson.toJsonTree(sizeList));
        responseObject.add("productTypeList", gson.toJsonTree(productTypeList));
        responseObject.addProperty("status", true);
        
        String toJson = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(toJson);
        s.close();
    }

    
}
