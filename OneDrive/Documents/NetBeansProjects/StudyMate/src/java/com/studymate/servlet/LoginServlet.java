package com.studymate.servlet;

import com.studymate.dao.UserDAO;
import com.studymate.model.User;
import com.studymate.util.Util;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = Util.trim(req.getParameter("email"));
        String password = Util.trim(req.getParameter("password"));
        try {
            User u = UserDAO.login(email, password);
            if (u == null) {
                req.setAttribute("error", "Invalid email or password.");
                req.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(req, resp);
                return;
            }
            HttpSession old = req.getSession(false);
            if (old != null) {
                old.invalidate(); // prevent session fixation
            }
            req.getSession(true).setAttribute("user", u);
            String next = "/dashboard";
            resp.sendRedirect(req.getContextPath() + next);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
