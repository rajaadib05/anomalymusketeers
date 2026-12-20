package com.studymate.servlet;

import com.studymate.dao.ReviewDAO;
import com.studymate.util.Util;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

/** Admin moderation: list all reviews and delete inappropriate ones. */
@WebServlet("/admin/reviews")
public class AdminReviewsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("reviews", ReviewDAO.list(0));
            req.getRequestDispatcher("/WEB-INF/jsp/adminReviews.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            ReviewDAO.delete(Util.toInt(req.getParameter("reviewId"), 0));
            Util.redirect(req, resp, "/admin/reviews", "Review deleted.", false);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
