package com.studymate.dao;

import com.studymate.model.*;
import com.studymate.util.DBUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Tutors are rows of `user` with role = 'tutor'. Subjects live in `subject` + `tutor_subject`. */
public class TutorDAO {

    public static List<Subject> allSubjects() throws SQLException {
        List<Subject> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT subjectID, subjectName FROM `subject` ORDER BY subjectName")) {
            while (rs.next()) {
                Subject s = new Subject();
                s.setSubjectId(rs.getInt(1));
                s.setSubjectName(rs.getString(2));
                list.add(s);
            }
        }
        return list;
    }

    public static List<Subject> subjectsOf(int tutorId) throws SQLException {
        List<Subject> list = new ArrayList<>();
        String sql = "SELECT s.subjectID, s.subjectName FROM tutor_subject ts "
                   + "JOIN `subject` s ON s.subjectID = ts.subjectID WHERE ts.tutorUserID = ? ORDER BY s.subjectName";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, tutorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Subject s = new Subject();
                    s.setSubjectId(rs.getInt(1));
                    s.setSubjectName(rs.getString(2));
                    list.add(s);
                }
            }
        }
        return list;
    }

    /** Search tutors by text (name / faculty / subject) and optional subject id (0 = any). */
    public static List<Tutor> search(String q, int subjectId) throws SQLException {
        StringBuilder sql = new StringBuilder(
            "SELECT u.userID FROM `user` u WHERE u.role = 'tutor' AND ("
          + "LOWER(u.name) LIKE ? OR LOWER(COALESCE(u.faculty,'')) LIKE ? OR EXISTS ("
          + "SELECT 1 FROM tutor_subject t2 JOIN `subject` s2 ON s2.subjectID = t2.subjectID "
          + "WHERE t2.tutorUserID = u.userID AND LOWER(s2.subjectName) LIKE ?))");
        if (subjectId > 0) {
            sql.append(" AND EXISTS (SELECT 1 FROM tutor_subject ts WHERE ts.tutorUserID = u.userID AND ts.subjectID = ?)");
        }
        sql.append(" ORDER BY u.name");
        List<Tutor> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql.toString())) {
            String like = "%" + q.toLowerCase() + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            if (subjectId > 0) {
                ps.setInt(4, subjectId);
            }
            List<Integer> ids = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt(1));
                }
            }
            for (int id : ids) {
                list.add(find(c, id));
            }
        }
        return list;
    }

    public static Tutor find(int tutorId) throws SQLException {
        try (Connection c = DBUtil.getConnection()) {
            return find(c, tutorId);
        }
    }

    private static Tutor find(Connection c, int tutorId) throws SQLException {
        Tutor t = null;
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT userID, name, faculty, bio, hourlyRate FROM `user` WHERE userID = ? AND role = 'tutor'")) {
            ps.setInt(1, tutorId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    t = new Tutor();
                    t.setTutorId(rs.getInt(1));
                    t.setFullName(rs.getString(2));
                    t.setFaculty(rs.getString(3));
                    t.setBio(rs.getString(4));
                    t.setHourlyRate(rs.getDouble(5));
                }
            }
        }
        if (t == null) {
            return null;
        }
        StringBuilder subj = new StringBuilder();
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT s.subjectName FROM tutor_subject ts JOIN `subject` s ON s.subjectID = ts.subjectID "
              + "WHERE ts.tutorUserID = ? ORDER BY s.subjectName")) {
            ps.setInt(1, tutorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    if (subj.length() > 0) {
                        subj.append(", ");
                    }
                    subj.append(rs.getString(1));
                }
            }
        }
        t.setSubjects(subj.toString());
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT AVG(r.rating), COUNT(*) FROM review r JOIN `session` s ON s.sessionID = r.sessionID "
              + "WHERE s.tutorUserID = ?")) {
            ps.setInt(1, tutorId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                t.setAvgRating(rs.getDouble(1));
                t.setReviewCount(rs.getInt(2));
            }
        }
        return t;
    }

    /** Edit-profile page (tutor part): bio, hourly rate and the subjects the tutor can teach. */
    public static void updateTutorSettings(int tutorId, String bio, double hourlyRate, int[] subjectIds)
            throws SQLException {
        try (Connection c = DBUtil.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE `user` SET bio = ?, hourlyRate = ? WHERE userID = ?")) {
                    ps.setString(1, bio);
                    ps.setDouble(2, hourlyRate);
                    ps.setInt(3, tutorId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement("DELETE FROM tutor_subject WHERE tutorUserID = ?")) {
                    ps.setInt(1, tutorId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT IGNORE INTO tutor_subject (tutorUserID, subjectID) "
                      + "SELECT ?, subjectID FROM `subject` WHERE subjectID = ?")) {
                    for (int sid : subjectIds) {
                        ps.setInt(1, tutorId);
                        ps.setInt(2, sid);
                        ps.executeUpdate();
                    }
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    // ---------- availability ----------
    public static List<Slot> upcomingSlots(int tutorId) throws SQLException {
        List<Slot> list = new ArrayList<>();
        String sql = "SELECT availabilityID, availabilityDate, availabilityTime, endTime FROM availability "
                   + "WHERE tutorUserID = ? AND availabilityDate >= CURDATE() AND endTime IS NOT NULL "
                   + "ORDER BY availabilityDate, availabilityTime";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, tutorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Slot s = new Slot();
                    s.setAvailId(rs.getInt(1));
                    s.setDate(rs.getDate(2));
                    s.setStartTime(rs.getTime(3));
                    s.setEndTime(rs.getTime(4));
                    list.add(s);
                }
            }
        }
        return list;
    }

    public static void addSlot(int tutorId, Date date, Time start, Time end) throws SQLException {
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(
                "INSERT INTO availability (tutorUserID, availabilityDate, availabilityTime, endTime) VALUES (?,?,?,?)")) {
            ps.setInt(1, tutorId);
            ps.setDate(2, date);
            ps.setTime(3, start);
            ps.setTime(4, end);
            ps.executeUpdate();
        }
    }

    public static void deleteSlot(int availId, int tutorId) throws SQLException {
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(
                "DELETE FROM availability WHERE availabilityID = ? AND tutorUserID = ?")) {
            ps.setInt(1, availId);
            ps.setInt(2, tutorId);
            ps.executeUpdate();
        }
    }
}
