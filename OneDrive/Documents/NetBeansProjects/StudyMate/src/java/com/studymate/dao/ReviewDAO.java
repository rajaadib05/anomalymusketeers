package com.studymate.dao;

import com.studymate.model.ReviewItem;
import com.studymate.util.DBUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Reviews of the `review` table. Keeps user.avgRate (tutor average) up to date. */
public class ReviewDAO {

    /** Student adds a review for a COMPLETED session. Returns error message or null. */
    public static String create(int sessionId, int studentId, int rating, String text) throws SQLException {
        if (rating < 1 || rating > 5) {
            return "Rating must be between 1 and 5.";
        }
        try (Connection c = DBUtil.getConnection()) {
            int tutorId = 0;
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT tutorUserID FROM `session` WHERE sessionID = ? AND studentUserID = ? AND status = 'COMPLETED'")) {
                ps.setInt(1, sessionId);
                ps.setInt(2, studentId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        tutorId = rs.getInt(1);
                    }
                }
            }
            if (tutorId == 0) {
                return "You can only review your own completed sessions.";
            }
            if (DBUtil.count(c, "SELECT COUNT(*) FROM review WHERE sessionID = ?", sessionId) > 0) {
                return "This session was already reviewed.";
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO review (sessionID, `comment`, rating) VALUES (?,?,?)")) {
                ps.setInt(1, sessionId);
                ps.setString(2, text);
                ps.setInt(3, rating);
                ps.executeUpdate();
            }
            refreshAvgRate(c, tutorId);
        }
        return null;
    }

    /** tutorId = 0 returns every review (admin moderation). */
    public static List<ReviewItem> list(int tutorId) throws SQLException {
        String sql = "SELECT r.reviewID, r.rating, r.`comment`, su.name AS student_name, "
                   + "tu.name AS tutor_name, s.subjectName FROM review r "
                   + "JOIN `session` s ON s.sessionID = r.sessionID "
                   + "JOIN `user` su ON su.userID = s.studentUserID "
                   + "JOIN `user` tu ON tu.userID = s.tutorUserID "
                   + (tutorId > 0 ? "WHERE s.tutorUserID = ? " : "") + "ORDER BY r.reviewID DESC";
        List<ReviewItem> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (tutorId > 0) {
                ps.setInt(1, tutorId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ReviewItem r = new ReviewItem();
                    r.setReviewId(rs.getInt("reviewID"));
                    r.setRating(rs.getInt("rating"));
                    r.setText(rs.getString("comment"));
                    r.setStudentName(rs.getString("student_name"));
                    r.setTutorName(rs.getString("tutor_name"));
                    r.setSubjectName(rs.getString("subjectName"));
                    list.add(r);
                }
            }
        }
        return list;
    }

    public static void delete(int reviewId) throws SQLException {
        try (Connection c = DBUtil.getConnection()) {
            int tutorId = 0;
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT s.tutorUserID FROM review r JOIN `session` s ON s.sessionID = r.sessionID WHERE r.reviewID = ?")) {
                ps.setInt(1, reviewId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        tutorId = rs.getInt(1);
                    }
                }
            }
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM review WHERE reviewID = ?")) {
                ps.setInt(1, reviewId);
                ps.executeUpdate();
            }
            if (tutorId > 0) {
                refreshAvgRate(c, tutorId);
            }
        }
    }

    /** user.avgRate = average rating of all reviews of this tutor (NULL when none). */
    private static void refreshAvgRate(Connection c, int tutorId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE `user` SET avgRate = (SELECT ROUND(AVG(r.rating), 2) FROM review r "
              + "JOIN `session` s ON s.sessionID = r.sessionID WHERE s.tutorUserID = ?) WHERE userID = ?")) {
            ps.setInt(1, tutorId);
            ps.setInt(2, tutorId);
            ps.executeUpdate();
        }
    }
}
