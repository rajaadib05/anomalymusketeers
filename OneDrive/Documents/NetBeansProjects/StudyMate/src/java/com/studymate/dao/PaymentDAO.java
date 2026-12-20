package com.studymate.dao;

import com.studymate.model.Booking;
import com.studymate.model.Payment;
import com.studymate.util.DBUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Payments of the `payment` table (one payment per session). */
public class PaymentDAO {

    /**
     * Student pays for a session. The fee = tutor's hourly rate x session hours.
     * Returns an error message, or null on success (the payment row is saved).
     * DEMO gateway: nothing is charged and no card details are stored.
     */
    public static synchronized String pay(int sessionId, int studentId, String method, String reference)
            throws SQLException {
        Booking b = BookingDAO.findForStudent(sessionId, studentId);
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
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "INSERT INTO payment (sessionID, paymentDate, totalPayment, paymentMethod, reference) "
               + "VALUES (?, CURDATE(), ?, ?, ?)")) {
            ps.setInt(1, sessionId);
            ps.setDouble(2, b.getAmount());
            ps.setString(3, method);
            ps.setString(4, reference);
            ps.executeUpdate();
        }
        return null;
    }

    private static final String SELECT =
        "SELECT p.paymentID, p.sessionID, p.paymentDate, p.totalPayment, p.paymentMethod, p.reference, "
      + "s.subjectName, s.sessionDate, su.name AS student_name, tu.name AS tutor_name "
      + "FROM payment p JOIN `session` s ON s.sessionID = p.sessionID "
      + "JOIN `user` su ON su.userID = s.studentUserID JOIN `user` tu ON tu.userID = s.tutorUserID ";

    public static List<Payment> forStudent(int studentId) throws SQLException {
        return query(SELECT + "WHERE s.studentUserID = ? ORDER BY p.paymentID DESC", studentId);
    }

    public static List<Payment> forTutor(int tutorId) throws SQLException {
        return query(SELECT + "WHERE s.tutorUserID = ? ORDER BY p.paymentID DESC", tutorId);
    }

    private static List<Payment> query(String sql, Object... params) throws SQLException {
        List<Payment> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Payment p = new Payment();
                    p.setPaymentId(rs.getInt("paymentID"));
                    p.setSessionId(rs.getInt("sessionID"));
                    p.setPaymentDate(rs.getDate("paymentDate"));
                    p.setTotalPayment(rs.getDouble("totalPayment"));
                    p.setMethod(rs.getString("paymentMethod"));
                    p.setReference(rs.getString("reference"));
                    p.setSubjectName(rs.getString("subjectName"));
                    p.setSessionDate(rs.getDate("sessionDate"));
                    p.setStudentName(rs.getString("student_name"));
                    p.setTutorName(rs.getString("tutor_name"));
                    list.add(p);
                }
            }
        }
        return list;
    }
}
