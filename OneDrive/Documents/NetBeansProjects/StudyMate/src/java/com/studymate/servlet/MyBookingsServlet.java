package com.studymate.servlet;

import com.studymate.dao.BookingDAO;
import com.studymate.model.Booking;
import com.studymate.util.CalendarUtil;
import java.util.List;
import com.studymate.model.User;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/myBookings")
public class MyBookingsServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = (User) req.getSession().getAttribute("user");
        try {
            List<Booking> list = BookingDAO.forStudent(u.getUserId());
            req.setAttribute("bookings", list);
            CalendarUtil.populate(req, list);
            req.getRequestDispatcher("/WEB-INF/jsp/myBookings.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
