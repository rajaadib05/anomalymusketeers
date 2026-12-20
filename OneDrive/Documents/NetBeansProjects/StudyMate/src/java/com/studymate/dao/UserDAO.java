package com.studymate.dao;

import com.studymate.model.User;
import com.studymate.util.DBUtil;
import com.studymate.util.PasswordUtil;
import java.sql.*;

/** Works on the `user` table of tutor_match. Roles are stored in lower case in the DB. */
public class UserDAO {

    private static final String COLS =
        "userID, name, email, UPPER(role) AS role, faculty, contactNo, eduLevel";

    private static User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUserId(rs.getInt("userID"));
        u.setFullName(rs.getString("name"));
        u.setEmail(rs.getString("email"));
        u.setRole(rs.getString("role"));
        u.setFaculty(rs.getString("faculty"));
        u.setContactNo(rs.getString("contactNo"));
        u.setEduLevel(rs.getString("eduLevel"));
        return u;
    }

    public static User findById(int userId) throws SQLException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT " + COLS + " FROM `user` WHERE userID = ?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /** Returns the user, or null when the email/password is wrong. */
    public static User login(String email, String password) throws SQLException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT " + COLS + ", password FROM `user` WHERE LOWER(email) = ?")) {
            ps.setString(1, email.toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                String stored = rs.getString("password");
                String hashed = PasswordUtil.hash(password);
                if (hashed.equals(stored)) {
                    return map(rs);
                }
                if (stored != null && stored.equals(password)) {
                    // old plain-text password from imported data: accept once and store it hashed
                    User u = map(rs);
                    setPasswordHash(c, u.getUserId(), hashed);
                    return u;
                }
            }
        }
        return null;
    }

    private static void setPasswordHash(Connection c, int userId, String hash) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE `user` SET password = ? WHERE userID = ?")) {
            ps.setString(1, hash);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    /** Registers a STUDENT or TUTOR. Returns an error message, or null on success. */
    public static String register(String name, String email, String password, String role,
                                  String faculty, String contactNo, String eduLevel) throws SQLException {
        try (Connection c = DBUtil.getConnection()) {
            if (DBUtil.count(c, "SELECT COUNT(*) FROM `user` WHERE LOWER(email) = ?", email.toLowerCase()) > 0) {
                return "That email is already registered.";
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO `user` (role, password, name, email, contactNo, eduLevel, faculty) "
                  + "VALUES (?,?,?,?,?,?,?)")) {
                ps.setString(1, role.toLowerCase());
                ps.setString(2, PasswordUtil.hash(password));
                ps.setString(3, name);
                ps.setString(4, email);
                ps.setString(5, contactNo.isEmpty() ? null : contactNo);
                ps.setString(6, eduLevel.isEmpty() ? null : eduLevel);
                ps.setString(7, faculty);
                ps.executeUpdate();
            }
        }
        return null;
    }

    /** Edit-profile page: personal details. Returns an error message, or null on success. */
    public static String updateDetails(int userId, String name, String email, String contactNo,
                                       String eduLevel, String faculty) throws SQLException {
        try (Connection c = DBUtil.getConnection()) {
            if (DBUtil.count(c, "SELECT COUNT(*) FROM `user` WHERE LOWER(email) = ? AND userID <> ?",
                    email.toLowerCase(), userId) > 0) {
                return "That email is used by another account.";
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE `user` SET name = ?, email = ?, contactNo = ?, eduLevel = ?, faculty = ? WHERE userID = ?")) {
                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, contactNo.isEmpty() ? null : contactNo);
                ps.setString(4, eduLevel.isEmpty() ? null : eduLevel);
                ps.setString(5, faculty.isEmpty() ? null : faculty);
                ps.setInt(6, userId);
                ps.executeUpdate();
            }
        }
        return null;
    }

    /** Edit-profile page: change password. Returns an error message, or null on success. */
    public static String changePassword(int userId, String current, String next) throws SQLException {
        try (Connection c = DBUtil.getConnection()) {
            String stored = null;
            try (PreparedStatement ps = c.prepareStatement("SELECT password FROM `user` WHERE userID = ?")) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        stored = rs.getString(1);
                    }
                }
            }
            if (stored == null || !(stored.equals(PasswordUtil.hash(current)) || stored.equals(current))) {
                return "Your current password is not correct.";
            }
            setPasswordHash(c, userId, PasswordUtil.hash(next));
        }
        return null;
    }
}
