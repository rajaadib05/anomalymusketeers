package com.studymate.servlet;

import com.studymate.dao.*;
import com.studymate.model.*;
import com.studymate.util.Util;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

/** Student rates a completed session. */
@WebServlet("/review")
public class ReviewServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = (User) req.getSession().getAttribute("user");
        try {
            Booking b = BookingDAO.findForStudent(Util.toInt(req.getParameter("bookingId"), 0), u.getUserId());
            if (b == null || !"COMPLETED".equals(b.getStatus()) || b.isReviewed()) {
                Util.redirect(req, resp, "/myBookings", "That session cannot be reviewed.", true);
                return;
            }
            req.setAttribute("booking", b);
            req.getRequestDispatcher("/WEB-INF/jsp/reviewForm.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = (User) req.getSession().getAttribute("user");
        String text = Util.trim(req.getParameter("text"));
        if (text.length() > 500) {
            text = text.substring(0, 500);
        }
        try {
            String error = ReviewDAO.create(Util.toInt(req.getParameter("bookingId"), 0), u.getUserId(),
                    Util.toInt(req.getParameter("rating"), 0), text);
            Util.redirect(req, resp, "/myBookings", error != null ? error : "Thank you for your review!", error != null);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
