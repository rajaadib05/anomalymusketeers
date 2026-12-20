package com.studymate.dao;

import com.studymate.model.Booking;
import com.studymate.util.DBUtil;
import com.studymate.util.Util;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** A booking is a row of the `session` table. status: PENDING / APPROVED / COMPLETED / CANCELLED. */
public class BookingDAO {

    private static final String SELECT =
        "SELECT s.sessionID, s.studentUserID, s.tutorUserID, su.name AS student_name, tu.name AS tutor_name, "
      + "s.subjectName, s.sessionDate, s.sessionTime, s.endTime, "
      + "COALESCE(TIME_TO_SEC(TIMEDIFF(s.endTime, s.sessionTime)) / 60, 0) AS duration_min, "
      + "s.status, tu.hourlyRate AS rate, "
      + "(SELECT COUNT(*) FROM review r WHERE r.sessionID = s.sessionID) AS reviewed, "
      + "(SELECT COUNT(*) FROM payment p WHERE p.sessionID = s.sessionID) AS paid "
      + "FROM `session` s JOIN `user` su ON su.userID = s.studentUserID "
      + "JOIN `user` tu ON tu.userID = s.tutorUserID ";

    private static final String ORDER = " ORDER BY s.sessionDate DESC, s.sessionTime DESC";

    public static List<Booking> forStudent(int studentId) throws SQLException {
        return query(SELECT + "WHERE s.studentUserID = ?" + ORDER, studentId);
    }

    public static List<Booking> forTutor(int tutorId) throws SQLException {
        return query(SELECT + "WHERE s.tutorUserID = ?" + ORDER, tutorId);
    }

    /** A booking that belongs to the student (review + payment pages). */
    public static Booking findForStudent(int bookingId, int studentId) throws SQLException {
        List<Booking> l = query(SELECT + "WHERE s.sessionID = ? AND s.studentUserID = ?", bookingId, studentId);
        return l.isEmpty() ? null : l.get(0);
    }

    private static List<Booking> query(String sql, Object... params) throws SQLException {
        List<Booking> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Booking b = new Booking();
                    b.setBookingId(rs.getInt("sessionID"));
                    b.setStudentId(rs.getInt("studentUserID"));
                    b.setTutorId(rs.getInt("tutorUserID"));
                    b.setStudentName(rs.getString("student_name"));
                    b.setTutorName(rs.getString("tutor_name"));
                    b.setSubjectName(rs.getString("subjectName"));
                    b.setDate(rs.getDate("sessionDate"));
                    b.setStartTime(rs.getTime("sessionTime"));
                    b.setEndTime(rs.getTime("endTime"));
                    b.setDurationMin(rs.getInt("duration_min"));
                    b.setStatus(rs.getString("status"));
                    b.setReviewed(rs.getInt("reviewed") > 0);
                    b.setPaid(rs.getInt("paid") > 0);
                    b.setRate(rs.getDouble("rate"));
                    b.setAmount(Util.money(b.getRate() * b.getDurationMin() / 60.0));
                    list.add(b);
                }
            }
        }
        return list;
    }

    /**
     * BUSINESS LOGIC - scheduling and conflict check.
     * Returns an error message, or null when the booking was saved (status PENDING).
     * The tutor's user row is locked (FOR UPDATE) so two students cannot grab the same time.
     */
    public static String create(int studentId, int tutorId, int subjectId,
                                Date date, Time start, Time end) throws SQLException {
        if (!end.after(start)) {
            return "End time must be after start time.";
        }
        if (date.toString().compareTo(new Date(System.currentTimeMillis()).toString()) < 0) {
            return "You cannot book a date in the past.";
        }
        try (Connection c = DBUtil.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement("SELECT userID FROM `user` WHERE userID = ? FOR UPDATE")) {
                    ps.setInt(1, tutorId);
                    ps.executeQuery().close();
                }
                // 1. tutor must teach the chosen subject
                String subjectName = null;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT s.subjectName FROM tutor_subject ts JOIN `subject` s ON s.subjectID = ts.subjectID "
                      + "WHERE ts.tutorUserID = ? AND ts.subjectID = ?")) {
                    ps.setInt(1, tutorId);
                    ps.setInt(2, subjectId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            subjectName = rs.getString(1);
                        }
                    }
                }
                if (subjectName == null) {
                    return "This tutor does not teach that subject.";
                }
                // 2. time must be inside one of the tutor's availability slots
                if (DBUtil.count(c, "SELECT COUNT(*) FROM availability WHERE tutorUserID = ? AND availabilityDate = ? "
                        + "AND availabilityTime <= ? AND endTime >= ?", tutorId, date, start, end) == 0) {
                    return "The tutor is not available at that time. Choose a time inside an availability slot.";
                }
                // 3. no overlap with PENDING/APPROVED sessions: existing.start < new.end AND existing.end > new.start
                if (DBUtil.count(c, "SELECT COUNT(*) FROM `session` WHERE tutorUserID = ? AND sessionDate = ? "
                        + "AND status IN ('PENDING','APPROVED') AND sessionTime < ? AND endTime > ?",
                        tutorId, date, end, start) > 0) {
                    return "Time slot already taken. Please choose another time.";
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO `session` (sessionDate, sessionTime, endTime, studentUserID, tutorUserID, "
                      + "subjectName, status) VALUES (?,?,?,?,?,?,'PENDING')")) {
                    ps.setDate(1, date);
                    ps.setTime(2, start);
                    ps.setTime(3, end);
                    ps.setInt(4, studentId);
                    ps.setInt(5, tutorId);
                    ps.setString(6, subjectName);
                    ps.executeUpdate();
                }
                c.commit();
                return null;
            } finally {
                c.rollback(); // no-op after commit; undoes everything when we returned early
            }
        }
    }

    /** Tutor changes status: PENDING -> APPROVED/CANCELLED, APPROVED -> COMPLETED/CANCELLED. */
    public static String updateStatus(int bookingId, int tutorId, String newStatus) throws SQLException {
        try (Connection c = DBUtil.getConnection()) {
            String cur = null;
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT status FROM `session` WHERE sessionID = ? AND tutorUserID = ?")) {
                ps.setInt(1, bookingId);
                ps.setInt(2, tutorId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        cur = rs.getString(1);
                    }
                }
            }
            if (cur == null) {
                return "Booking not found.";
            }
            boolean ok = ("PENDING".equals(cur) && ("APPROVED".equals(newStatus) || "CANCELLED".equals(newStatus)))
                      || ("APPROVED".equals(cur) && ("COMPLETED".equals(newStatus) || "CANCELLED".equals(newStatus)));
            if (!ok) {
                return "Cannot change status from " + cur + " to " + newStatus + ".";
            }
            try (PreparedStatement ps = c.prepareStatement("UPDATE `session` SET status = ? WHERE sessionID = ?")) {
                ps.setString(1, newStatus);
                ps.setInt(2, bookingId);
                ps.executeUpdate();
            }
        }
        return null;
    }
}
