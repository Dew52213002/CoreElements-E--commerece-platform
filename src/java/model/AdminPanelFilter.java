package model;

import java.io.IOException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 *
 * @author DEWMINI
 */
@WebFilter(filterName = "AdminPanelFilter", urlPatterns = {"/add-product.html", "/product-management.html", "/product-reports.html", "/user-reports.html"})
public class AdminPanelFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        HttpSession s = req.getSession(false);

        res.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        res.setHeader("Pragma", "no-cache");
        res.setHeader("Expires", "0");

        if (s != null && s.getAttribute("user") != null) {
            Integer userStatus = (Integer) s.getAttribute("userStatus");
            if (userStatus != null && userStatus == 1) {
                chain.doFilter(request, response);
            } else {
                res.sendRedirect("index.html");
            }
        } else {
            res.sendRedirect("index.html");
        }
    }

    @Override
    public void destroy() {
    }

}
