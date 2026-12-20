package com.studymate.servlet;

import com.studymate.dao.BookingDAO;
import com.studymate.dao.PaymentDAO;
import com.studymate.model.Booking;
import com.studymate.model.User;
import com.studymate.util.Util;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Calendar;
import java.util.Random;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

/** Student payment page: GET /payment?sessionId=5 shows the bill, POST pays it. */
@WebServlet("/payment")
public class PaymentServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = (User) req.getSession().getAttribute("user");
        try {
            Booking b = BookingDAO.findForStudent(Util.toInt(req.getParameter("sessionId"), 0), u.getUserId());
            String problem = checkPayable(b);
            if (problem != null) {
                Util.redirect(req, resp, "/myBookings", problem, true);
                return;
            }
            req.setAttribute("booking", b);
            req.setAttribute("methods", Util.PAY_METHODS);
            req.getRequestDispatcher("/WEB-INF/jsp/payment.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = (User) req.getSession().getAttribute("user");
        int sessionId = Util.toInt(req.getParameter("sessionId"), 0);
        String method = Util.trim(req.getParameter("method"));
        String back = "/payment?sessionId=" + sessionId;
        try {
            if (!Util.PAY_METHODS.contains(method)) {
                Util.redirect(req, resp, back, "Please choose a payment method.", true);
                return;
            }
            if (method.equals(Util.PAY_METHODS.get(0))) {            // card: validate format only, never stored
                String error = checkCard(Util.trim(req.getParameter("cardNumber")),
                        Util.trim(req.getParameter("expiry")), Util.trim(req.getParameter("cvv")));
                if (error != null) {
                    Util.redirect(req, resp, back, error, true);
                    return;
                }
            }
            String reference = String.format("SM%1$tY%1$tm%1$td-%2$d-%3$04d",
                    Calendar.getInstance(), sessionId, new Random().nextInt(10000));
            String error = PaymentDAO.pay(sessionId, u.getUserId(), method, reference);
            if (error != null) {
                Util.redirect(req, resp, "/myBookings", error, true);
            } else {
                Util.redirect(req, resp, "/payments", "Payment successful. Receipt reference " + reference + ".", false);
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private static String checkPayable(Booking b) {
        if (b == null) {
            return "Session not found.";
        }
        if (!"APPROVED".equals(b.getStatus()) && !"COMPLETED".equals(b.getStatus())) {
            return "You can pay once the tutor has approved the session.";
        }
        if (b.isPaid()) {
            return "This session is already paid.";
        }
        if (b.getAmount() <= 0) {
            return "This session is free - no payment is needed.";
        }
        return null;
    }

    private static String checkCard(String number, String expiry, String cvv) {
        String digits = number.replaceAll("[ -]", "");
        if (!digits.matches("\\d{13,19}")) {
            return "Please enter a valid card number (13 to 19 digits).";
        }
        if (!expiry.matches("(0[1-9]|1[0-2])/\\d{2}")) {
            return "Expiry date must look like MM/YY.";
        }
        int month = Integer.parseInt(expiry.substring(0, 2));
        int year = 2000 + Integer.parseInt(expiry.substring(3, 5));
        Calendar now = Calendar.getInstance();
        if (year < now.get(Calendar.YEAR) || (year == now.get(Calendar.YEAR) && month < now.get(Calendar.MONTH) + 1)) {
            return "This card has expired.";
        }
        if (!cvv.matches("\\d{3,4}")) {
            return "CVV must be 3 or 4 digits.";
        }
        return null;
    }
}
