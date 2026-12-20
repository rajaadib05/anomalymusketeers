package com.studymate.servlet;

import com.studymate.dao.BookingDAO;
import com.studymate.model.Booking;
import com.studymate.util.CalendarUtil;
import java.util.List;
import com.studymate.model.User;
import com.studymate.util.Util;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

/** Tutor views incoming bookings and updates their status. */
@WebServlet("/tutor/bookings")
public class ManageBookingsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = (User) req.getSession().getAttribute("user");
        try {
            List<Booking> list = BookingDAO.forTutor(u.getUserId());
            req.setAttribute("bookings", list);
            CalendarUtil.populate(req, list);
            req.getRequestDispatcher("/WEB-INF/jsp/manageBookings.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = (User) req.getSession().getAttribute("user");
        try {
            String error = BookingDAO.updateStatus(Util.toInt(req.getParameter("bookingId"), 0),
                    u.getUserId(), Util.trim(req.getParameter("status")));
            if (error != null) {
                Util.redirect(req, resp, "/tutor/bookings", error, true);
            } else {
                Util.redirect(req, resp, "/tutor/bookings", "Booking status updated.", false);
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
