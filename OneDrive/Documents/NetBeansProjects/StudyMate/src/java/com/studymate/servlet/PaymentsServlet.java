package com.studymate.servlet;

import com.studymate.dao.PaymentDAO;
import com.studymate.model.Payment;
import com.studymate.model.User;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

/** Student: payments made. Tutor: earnings received. (Not available to admin.) */
@WebServlet("/payments")
public class PaymentsServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = (User) req.getSession().getAttribute("user");
        try {
            List<Payment> list;
            if ("STUDENT".equals(u.getRole())) {
                list = PaymentDAO.forStudent(u.getUserId());
            } else if ("TUTOR".equals(u.getRole())) {
                list = PaymentDAO.forTutor(u.getUserId());
            } else {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "You do not have permission to open this page.");
                return;
            }
            double total = 0;
            for (Payment p : list) {
                total += p.getTotalPayment();
            }
            req.setAttribute("payments", list);
            req.setAttribute("paymentTotal", total);
            req.getRequestDispatcher("/WEB-INF/jsp/payments.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
