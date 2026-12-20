package com.studymate.filter;

import com.studymate.model.User;
import java.io.IOException;
import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.*;

/** Login check + role-based access control for every request. */
@WebFilter("/*")
public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig f) { }

    @Override
    public void doFilter(ServletRequest r, ServletResponse s, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) r;
        HttpServletResponse resp = (HttpServletResponse) s;
        req.setCharacterEncoding("UTF-8");
        String path = req.getServletPath();

        boolean isPublic = path.equals("/login") || path.equals("/register") || path.equals("/")
                || path.equals("/index.jsp") || path.startsWith("/css/") || path.startsWith("/js/");
        HttpSession session = req.getSession(false);
        User u = session == null ? null : (User) session.getAttribute("user");

        if (!isPublic && u == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        if (u != null) {
            String role = u.getRole();
            boolean allowed = true;
            if (path.startsWith("/admin/")) {
                allowed = "ADMIN".equals(role);
            } else if (path.startsWith("/tutor/")) {
                allowed = "TUTOR".equals(role);
            } else if (path.equals("/payments")) {
                allowed = "STUDENT".equals(role) || "TUTOR".equals(role);   // no payments page for admin
            } else if (path.equals("/booking") || path.equals("/myBookings") || path.equals("/review") || path.equals("/payment")) {
                allowed = "STUDENT".equals(role);
            }
            if (!allowed) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "You do not have permission to open this page.");
                return;
            }
        }
        chain.doFilter(r, s);
    }

    @Override
    public void destroy() { }
}
