package com.studymate.servlet;

import com.studymate.dao.BookingDAO;
import com.studymate.model.User;
import com.studymate.util.Util;
import java.io.IOException;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

/** Student creates a booking (runs the double-booking check in BookingDAO). */
@WebServlet("/booking")
public class BookingServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User student = (User) req.getSession().getAttribute("user");
        int tutorId = Util.toInt(req.getParameter("tutorId"), 0);
        String back = "/tutors?id=" + tutorId;
        try {
            int subjectId = Util.toInt(req.getParameter("subjectId"), 0);
            Date date = Date.valueOf(req.getParameter("date"));
            Time start = Time.valueOf(Util.trim(req.getParameter("start")) + ":00");
            Time end = Time.valueOf(Util.trim(req.getParameter("end")) + ":00");
            String error = BookingDAO.create(student.getUserId(), tutorId, subjectId, date, start, end);
            if (error != null) {
                Util.redirect(req, resp, back, error, true);
            } else {
                Util.redirect(req, resp, "/myBookings", "Booking requested. Waiting for the tutor to approve.", false);
            }
        } catch (IllegalArgumentException e) {
            Util.redirect(req, resp, back, "Please enter a valid date and time.", true);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
