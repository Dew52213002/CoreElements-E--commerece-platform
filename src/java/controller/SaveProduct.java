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
import hibernate.User;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Date;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;

/**
 *
 * @author DEWMINI
 */
@MultipartConfig
@WebServlet(name = "SaveProduct", urlPatterns = {"/SaveProduct"})
public class SaveProduct extends HttpServlet {
    
    private static final int PENDING_STATUS_ID = 1;
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String categoryId = request.getParameter("categoryId");
        String productTypeId = request.getParameter("productTypeId");
        String title = request.getParameter("title");
        String description = request.getParameter("description");
        String brandId = request.getParameter("brandId");
        String colorId = request.getParameter("colorId");
        String sizeId = request.getParameter("sizeId");
        String qty = request.getParameter("qty");
        String price = request.getParameter("price");

        Part part1 = request.getPart("image1");
        Part part2 = request.getPart("image2");
        Part part3 = request.getPart("image3");
        Part part4 = request.getPart("image4");

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        SessionFactory sf = HibernateUtil.getSessionFactory();
        Session s = sf.openSession();

        //validation
        if (request.getSession().getAttribute("user") == null) {
            responseObject.addProperty("message", "Please sign in!");
        } else if (!Util.isInteger(categoryId)) {
            responseObject.addProperty("message", "Invalid Category!");
        } else if (Integer.parseInt(categoryId) == 0) {
            responseObject.addProperty("message", "Please select a Category!");
        } else if (!Util.isInteger(productTypeId)) {
            responseObject.addProperty("message", "Invalid Type!");
        } else if (Integer.parseInt(productTypeId) == 0) {
            responseObject.addProperty("message", "Please select a Type!");
        } else if (title.isEmpty()) {
            responseObject.addProperty("message", "Product title can not be empty");
        } else if (description.isEmpty()) {
            responseObject.addProperty("message", "Product description can not be empty");
        } else if (!Util.isInteger(brandId)) {
            responseObject.addProperty("message", "Invalid Brand");
        } else if (Integer.parseInt(brandId) == 0) {
            responseObject.addProperty("message", "Please select a valid Brand");
        } else if (!Util.isInteger(colorId)) {
            responseObject.addProperty("message", "Invalid color");
        } else if (Integer.parseInt(colorId) == 0) {
            responseObject.addProperty("message", "Please select a valid color");
        } else if (!Util.isInteger(sizeId)) {
            responseObject.addProperty("message", "Invalid Size");
        } else if (Integer.parseInt(sizeId) == 0) {
            responseObject.addProperty("message", "Please select a valid Size");
        } else if (!Util.isInteger(qty)) {
            responseObject.addProperty("message", "Invalid quantity");
        } else if (Integer.parseInt(qty) <= 0) {
            responseObject.addProperty("message", "Quantity must be greater than 0");
        } else if (!Util.isDouble(price)) {
            responseObject.addProperty("message", "Invalid price");
        } else if (Double.parseDouble(price) <= 0) {
            responseObject.addProperty("message", "Price must be greater than 0");
        } else if (part1.getSubmittedFileName() == null) {
            responseObject.addProperty("message", "Product image one is required");
        } else if (part2.getSubmittedFileName() == null) {
            responseObject.addProperty("message", "Product image two is required");
        } else if (part3.getSubmittedFileName() == null) {
            responseObject.addProperty("message", "Product image three is required");
        } else if (part3.getSubmittedFileName() == null) {
            responseObject.addProperty("message", "Product image four is required");
        } else {

            Category category = (Category) s.get(Category.class, Integer.valueOf(categoryId));
            if (category == null) {
                responseObject.addProperty("message", "Please select a valid Category Name!");
            } else {

                ProductType productType = (ProductType) s.get(ProductType.class, Integer.parseInt(productTypeId));
                if (productType == null) {
                    responseObject.addProperty("message", "Please select a valid Product Type Name!");
                } else {

                    Brand brand = (Brand) s.get(Brand.class, Integer.valueOf(brandId));
                    if (brand == null) {
                        responseObject.addProperty("message", "Please select a valid Brand!");
                    } else {
                        
                        Color color = (Color) s.get(Color.class, Integer.valueOf(colorId));
                        if (color == null) {
                            responseObject.addProperty("message", "Please select a valid Color!");
                        } else {
                            
                            Size size = (Size) s.get(Size.class, Integer.valueOf(sizeId));
                            if (size == null) {
                                responseObject.addProperty("message", "Please select a valid Size!");
                            } else {

                                Product p = new Product();
                                p.setCategory(category);
                                p.setProductType(productType);
                                p.setTitle(title);
                                p.setDescription(description);
                                p.setBrand(brand);
                                p.setColor(color);
                                p.setSize(size);
                                p.setQty(Integer.parseInt(qty));
                                p.setPrice(Double.parseDouble(price));

                                ProductStatus productStatus = (ProductStatus) s.get(ProductStatus.class, PENDING_STATUS_ID);
                                p.setProductStatus(productStatus);
                                User user = (User) request.getSession().getAttribute("user");

                                Criteria c1 = s.createCriteria(User.class);
                                c1.add(Restrictions.eq("email", user.getEmail()));
                                User u1 = (User) c1.uniqueResult();
                                p.setUser(u1);
                                p.setCreated_at(new Date());

                                int id = (int) s.save(p);
                                s.beginTransaction().commit();
                                s.close();

                                //image uploading
                                String appPath = getServletContext().getRealPath(""); //Full path of the Web Pages folder

                                String newPath = appPath.replace("build" + File.separator + "web", "web" + File.separator + "product-images");

                                File productFolder = new File(newPath, String.valueOf(id));
                                productFolder.mkdir();

                                File file1 = new File(productFolder, "image1.png");
                                Files.copy(part1.getInputStream(), file1.toPath(), StandardCopyOption.REPLACE_EXISTING);

                                File file2 = new File(productFolder, "image2.png");
                                Files.copy(part2.getInputStream(), file2.toPath(), StandardCopyOption.REPLACE_EXISTING);

                                File file3 = new File(productFolder, "image3.png");
                                Files.copy(part3.getInputStream(), file3.toPath(), StandardCopyOption.REPLACE_EXISTING);
                                
                                File file4 = new File(productFolder, "image4.png");
                                Files.copy(part4.getInputStream(), file4.toPath(), StandardCopyOption.REPLACE_EXISTING);
                                //image uploading

                                responseObject.addProperty("status", true);
                            }
                        }
                    }
                }

            }
        }

        //send response
        Gson gson = new Gson();
        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(responseObject));
        //send response
    }

}
