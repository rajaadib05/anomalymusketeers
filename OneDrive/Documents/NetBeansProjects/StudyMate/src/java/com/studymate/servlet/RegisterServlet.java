package com.studymate.servlet;

import com.studymate.dao.UserDAO;
import com.studymate.util.Util;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("eduLevels", Util.EDU_LEVELS);
        req.getRequestDispatcher("/WEB-INF/jsp/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String name = Util.trim(req.getParameter("fullName"));
        String email = Util.trim(req.getParameter("email"));
        String password = Util.trim(req.getParameter("password"));
        String role = Util.trim(req.getParameter("role"));
        String faculty = Util.trim(req.getParameter("faculty"));
        String contactNo = Util.trim(req.getParameter("contactNo"));
        String eduLevel = Util.trim(req.getParameter("eduLevel"));

        String error = null;
        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || faculty.isEmpty()) {
            error = "Please fill in all required fields.";
        } else if (name.length() > 100 || email.length() > 100 || faculty.length() > 80) {
            error = "One of the fields is too long.";
        } else if (!email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            error = "Please enter a valid email address.";
        } else if (password.length() < 6) {
            error = "Password must be at least 6 characters.";
        } else if (!contactNo.isEmpty() && !contactNo.matches("^[0-9+\\- ]{7,20}$")) {
            error = "Contact number may only contain digits, spaces, + and -.";
        } else if (!eduLevel.isEmpty() && !Util.EDU_LEVELS.contains(eduLevel)) {
            error = "Please choose a valid education level.";
        } else if (!"STUDENT".equals(role) && !"TUTOR".equals(role)) {
            error = "Please choose a role.";
        }
        try {
            if (error == null) {
                error = UserDAO.register(name, email, password, role, faculty, contactNo, eduLevel);
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        if (error != null) {
            req.setAttribute("error", error);
            req.setAttribute("eduLevels", Util.EDU_LEVELS);
            req.getRequestDispatcher("/WEB-INF/jsp/register.jsp").forward(req, resp);
            return;
        }
        Util.redirect(req, resp, "/login", "Registration successful. Please log in.", false);
    }
}
