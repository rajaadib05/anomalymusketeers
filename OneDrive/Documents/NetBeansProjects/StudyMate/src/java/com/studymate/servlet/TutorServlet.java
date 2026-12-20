package com.studymate.servlet;

import com.studymate.dao.*;
import com.studymate.model.Tutor;
import com.studymate.util.Util;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

/** /tutors = directory with search; /tutors?id=5 = one tutor's profile page. */
@WebServlet("/tutors")
public class TutorServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            int id = Util.toInt(req.getParameter("id"), 0);
            if (id > 0) {
                Tutor t = TutorDAO.find(id);
                if (t == null) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Tutor not found");
                    return;
                }
                req.setAttribute("tutor", t);
                req.setAttribute("tutorSubjects", TutorDAO.subjectsOf(id));
                req.setAttribute("slots", TutorDAO.upcomingSlots(id));
                req.setAttribute("reviews", ReviewDAO.list(id));
                req.getRequestDispatcher("/WEB-INF/jsp/tutorProfile.jsp").forward(req, resp);
            } else {
                String q = Util.trim(req.getParameter("q"));
                int subjectId = Util.toInt(req.getParameter("subjectId"), 0);
                req.setAttribute("q", q);
                req.setAttribute("subjectId", subjectId);
                req.setAttribute("subjects", TutorDAO.allSubjects());
                req.setAttribute("tutors", TutorDAO.search(q, subjectId));
                req.getRequestDispatcher("/WEB-INF/jsp/tutors.jsp").forward(req, resp);
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
