package com.studymate.servlet;

import com.studymate.dao.TutorDAO;
import com.studymate.model.User;
import com.studymate.util.Util;
import java.io.IOException;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

/** Tutor creates / deletes availability slots. */
@WebServlet("/tutor/availability")
public class AvailabilityServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = (User) req.getSession().getAttribute("user");
        try {
            req.setAttribute("slots", TutorDAO.upcomingSlots(u.getUserId()));
            req.getRequestDispatcher("/WEB-INF/jsp/availability.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = (User) req.getSession().getAttribute("user");
        try {
            if ("delete".equals(req.getParameter("action"))) {
                TutorDAO.deleteSlot(Util.toInt(req.getParameter("availId"), 0), u.getUserId());
                Util.redirect(req, resp, "/tutor/availability", "Slot removed.", false);
                return;
            }
            Date date = Date.valueOf(req.getParameter("date"));
            Time start = Time.valueOf(Util.trim(req.getParameter("start")) + ":00");
            Time end = Time.valueOf(Util.trim(req.getParameter("end")) + ":00");
            if (!end.after(start)) {
                Util.redirect(req, resp, "/tutor/availability", "End time must be after start time.", true);
            } else if (date.toString().compareTo(new Date(System.currentTimeMillis()).toString()) < 0) {
                Util.redirect(req, resp, "/tutor/availability", "Date cannot be in the past.", true);
            } else {
                TutorDAO.addSlot(u.getUserId(), date, start, end);
                Util.redirect(req, resp, "/tutor/availability", "Availability added.", false);
            }
        } catch (IllegalArgumentException e) {
            Util.redirect(req, resp, "/tutor/availability", "Please enter a valid date and time.", true);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
