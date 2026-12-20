package com.studymate.dao;

import com.studymate.model.Stat;
import com.studymate.util.DBUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DashboardDAO {

    private static final String HOURS_EXPR = "SUM(TIME_TO_SEC(TIMEDIFF(s.endTime, s.sessionTime))) / 3600";

    /** Most requested subjects (number of sessions per subject). */
    public static List<Stat> topSubjects() throws SQLException {
        return stats("SELECT s.subjectName, COUNT(*) AS total FROM `session` s "
                   + "WHERE s.subjectName IS NOT NULL AND s.status <> 'CANCELLED' "
                   + "GROUP BY s.subjectName ORDER BY total DESC LIMIT 6");
    }

    /** Average student rating per tutor. */
    public static List<Stat> avgRatingPerTutor() throws SQLException {
        return stats("SELECT u.name, AVG(r.rating) AS avg_rating FROM review r "
                   + "JOIN `session` s ON s.sessionID = r.sessionID "
                   + "JOIN `user` u ON u.userID = s.tutorUserID "
                   + "GROUP BY u.userID, u.name ORDER BY avg_rating DESC");
    }

    /** Total completed hours per faculty (faculty of the tutor). */
    public static List<Stat> hoursPerFaculty() throws SQLException {
        return stats("SELECT u.faculty, " + HOURS_EXPR + " AS hours FROM `session` s "
                   + "JOIN `user` u ON u.userID = s.tutorUserID "
                   + "WHERE s.status = 'COMPLETED' AND s.endTime IS NOT NULL "
                   + "GROUP BY u.faculty ORDER BY hours DESC");
    }

    /** Total hours of COMPLETED sessions. */
    public static double totalHoursCompleted() throws SQLException {
        try (Connection c = DBUtil.getConnection(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COALESCE(" + HOURS_EXPR + ", 0) FROM `session` s "
                     + "WHERE s.status = 'COMPLETED' AND s.endTime IS NOT NULL")) {
            rs.next();
            return rs.getDouble(1);
        }
    }

    public static double overallAvgRating() throws SQLException {
        try (Connection c = DBUtil.getConnection(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT AVG(rating) FROM review")) {
            rs.next();
            return rs.getDouble(1);
        }
    }

    public static int[] totals() throws SQLException {
        try (Connection c = DBUtil.getConnection()) {
            return new int[] {
                DBUtil.count(c, "SELECT COUNT(*) FROM `session`"),
                DBUtil.count(c, "SELECT COUNT(*) FROM `user` WHERE role = 'tutor'"),
                DBUtil.count(c, "SELECT COUNT(*) FROM `user` WHERE role = 'student'")
            };
        }
    }

    private static List<Stat> stats(String sql) throws SQLException {
        List<Stat> list = new ArrayList<>();
        double max = 0;
        try (Connection c = DBUtil.getConnection(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Stat s = new Stat();
                String label = rs.getString(1);
                s.setLabel(label == null || label.isEmpty() ? "(not set)" : label);
                s.setValue(rs.getDouble(2));
                max = Math.max(max, s.getValue());
                list.add(s);
            }
        }
        for (Stat s : list) {
            s.setPercent(max > 0 ? (int) Math.round(s.getValue() * 100 / max) : 0);
        }
        return list;
    }
}
