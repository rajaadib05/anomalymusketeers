package com.studymate.servlet;

import com.studymate.dao.TutorDAO;
import com.studymate.dao.UserDAO;
import com.studymate.model.Subject;
import com.studymate.model.User;
import com.studymate.util.Util;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

/** Edit profile page - available to students, tutors and admins. */
@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User sessionUser = (User) req.getSession().getAttribute("user");
        try {
            req.setAttribute("me", UserDAO.findById(sessionUser.getUserId()));
            req.setAttribute("eduLevels", Util.EDU_LEVELS);
            if ("TUTOR".equals(sessionUser.getRole())) {
                Set<Integer> mine = new HashSet<>();
                for (Subject s : TutorDAO.subjectsOf(sessionUser.getUserId())) {
                    mine.add(s.getSubjectId());
                }
                req.setAttribute("tutor", TutorDAO.find(sessionUser.getUserId()));
                req.setAttribute("subjects", TutorDAO.allSubjects());
                req.setAttribute("mine", mine);
            }
            req.getRequestDispatcher("/WEB-INF/jsp/profile.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        User u = (User) session.getAttribute("user");
        try {
            if ("password".equals(req.getParameter("action"))) {
                changePassword(req, resp, u);
            } else {
                saveDetails(req, resp, session, u);
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void saveDetails(HttpServletRequest req, HttpServletResponse resp, HttpSession session, User u)
            throws SQLException, IOException {
        String name = Util.trim(req.getParameter("fullName"));
        String email = Util.trim(req.getParameter("email"));
        String contactNo = Util.trim(req.getParameter("contactNo"));
        String eduLevel = Util.trim(req.getParameter("eduLevel"));
        String faculty = Util.trim(req.getParameter("faculty"));
        boolean tutor = "TUTOR".equals(u.getRole());

        String error = null;
        double rate = 0;
        if (name.isEmpty() || email.isEmpty()) {
            error = "Name and email are required.";
        } else if (name.length() > 100 || email.length() > 100 || faculty.length() > 80) {
            error = "One of the fields is too long.";
        } else if (!email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            error = "Please enter a valid email address.";
        } else if (!contactNo.isEmpty() && !contactNo.matches("^[0-9+\\- ]{7,20}$")) {
            error = "Contact number may only contain digits, spaces, + and -.";
        } else if (!eduLevel.isEmpty() && !Util.EDU_LEVELS.contains(eduLevel)) {
            error = "Please choose a valid education level.";
        } else if (!"ADMIN".equals(u.getRole()) && faculty.isEmpty()) {
            error = "Faculty is required.";
        }
        if (error == null && tutor) {
            try {
                rate = Double.parseDouble(Util.trim(req.getParameter("hourlyRate")));
                if (rate < 0 || rate > 500) {
                    error = "Hourly rate must be between RM 0 and RM 500.";
                }
            } catch (NumberFormatException e) {
                error = "Please enter a valid hourly rate (for example 15.00).";
            }
        }
        if (error == null) {
            error = UserDAO.updateDetails(u.getUserId(), name, email, contactNo, eduLevel, faculty);
        }
        if (error != null) {
            Util.redirect(req, resp, "/profile", error, true);
            return;
        }
        if (tutor) {
            String bio = Util.trim(req.getParameter("bio"));
            if (bio.length() > 500) {
                bio = bio.substring(0, 500);
            }
            String[] raw = req.getParameterValues("subjectId");
            int[] ids = new int[raw == null ? 0 : raw.length];
            for (int i = 0; i < ids.length; i++) {
                ids[i] = Util.toInt(raw[i], 0);
            }
            TutorDAO.updateTutorSettings(u.getUserId(), bio, Util.money(rate), ids);
        }
        // keep the logged-in user object (sidebar, avatar) in sync
        session.setAttribute("user", UserDAO.findById(u.getUserId()));
        Util.redirect(req, resp, "/profile", "Profile updated.", false);
    }

    private void changePassword(HttpServletRequest req, HttpServletResponse resp, User u)
            throws SQLException, IOException {
        String current = Util.trim(req.getParameter("currentPassword"));
        String next = Util.trim(req.getParameter("newPassword"));
        String confirm = Util.trim(req.getParameter("confirmPassword"));
        String error = null;
        if (current.isEmpty() || next.isEmpty()) {
            error = "Please fill in all password fields.";
        } else if (next.length() < 6) {
            error = "New password must be at least 6 characters.";
        } else if (!next.equals(confirm)) {
            error = "New password and confirmation do not match.";
        } else {
            error = UserDAO.changePassword(u.getUserId(), current, next);
        }
        Util.redirect(req, resp, "/profile", error != null ? error : "Password changed.", error != null);
    }
}
