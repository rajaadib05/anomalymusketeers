package com.studymate.servlet;

import com.studymate.dao.BookingDAO;
import com.studymate.dao.DashboardDAO;
import com.studymate.model.Booking;
import com.studymate.model.User;
import com.studymate.util.CalendarUtil;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

/**
 * Dashboard for every role (ADMIN, TUTOR, STUDENT): the community overview.
 * Tutors and students also get their month calendar + upcoming sessions.
 */
@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = (User) req.getSession().getAttribute("user");
        try {
            int[] t = DashboardDAO.totals();
            req.setAttribute("totalBookings", t[0]);
            req.setAttribute("totalTutors", t[1]);
            req.setAttribute("totalStudents", t[2]);
            req.setAttribute("overallRating", DashboardDAO.overallAvgRating());
            req.setAttribute("hoursCompleted", DashboardDAO.totalHoursCompleted());
            req.setAttribute("topSubjects", DashboardDAO.topSubjects());
            req.setAttribute("tutorRatings", DashboardDAO.avgRatingPerTutor());
            req.setAttribute("facultyHours", DashboardDAO.hoursPerFaculty());

            if ("STUDENT".equals(u.getRole())) {
                List<Booking> mine = BookingDAO.forStudent(u.getUserId());
                CalendarUtil.populate(req, mine);
            } else if ("TUTOR".equals(u.getRole())) {
                List<Booking> mine = BookingDAO.forTutor(u.getUserId());
                CalendarUtil.populate(req, mine);
            }
            req.getRequestDispatcher("/WEB-INF/jsp/dashboard.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
