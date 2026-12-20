package com.studymate.util;

import java.sql.*;

/**
 * JDBC helper for the MySQL database "tutor_match".
 * initSchema() checks the imported dump and ADDS what StudyMate needs
 * (extra columns/tables). Existing tables and rows are never removed.
 */
public class DBUtil {

    // ---- change these 3 values to match your MySQL ----
    private static final String URL = "jdbc:mysql://localhost:3306/tutor_match"
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&useUnicode=true&characterEncoding=UTF-8";
    private static final String USER = "root";
    private static final String PASS = "";
    // ---------------------------------------------------

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");          // Connector/J 8.x
        } catch (ClassNotFoundException e1) {
            try {
                Class.forName("com.mysql.jdbc.Driver");         // Connector/J 5.x
            } catch (ClassNotFoundException e2) {
                throw new SQLException("MySQL JDBC driver not found. Add the 'MySQL JDBC Driver' library.", e2);
            }
        }
        return DriverManager.getConnection(URL, USER, PASS);
    }

    /** Runs a "SELECT COUNT(*) ..." query with the given parameters. */
    public static int count(Connection c, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    // ------------------------------------------------------------------
    // schema upgrade
    // ------------------------------------------------------------------
    private static boolean tableExists(Connection c, String table) throws SQLException {
        return count(c, "SELECT COUNT(*) FROM information_schema.TABLES "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ?", table) > 0;
    }

    private static boolean columnExists(Connection c, String table, String column) throws SQLException {
        return count(c, "SELECT COUNT(*) FROM information_schema.COLUMNS "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND COLUMN_NAME = ?", table, column) > 0;
    }

    private static void addColumn(Connection c, String table, String column, String definition) throws SQLException {
        if (!columnExists(c, table, column)) {
            try (Statement st = c.createStatement()) {
                st.executeUpdate("ALTER TABLE `" + table + "` ADD COLUMN `" + column + "` " + definition);
            }
        }
    }

    /** The dump only has AUTO_INCREMENT on user.userID - add it to the other primary keys. */
    private static void makeAutoIncrement(Connection c, String table, String column) throws SQLException {
        if (count(c, "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() "
                + "AND TABLE_NAME = ? AND COLUMN_NAME = ? AND EXTRA LIKE '%auto_increment%'", table, column) == 0) {
            try (Statement st = c.createStatement()) {
                st.executeUpdate("ALTER TABLE `" + table + "` MODIFY `" + column + "` INT NOT NULL AUTO_INCREMENT");
            }
        }
    }

    private static final String[] SUBJECTS = {
        "Mathematics", "Physics", "Chemistry", "Programming", "Database Systems",
        "Statistics", "Accounting", "English"
    };

    public static void initSchema() throws SQLException {
        try (Connection c = getConnection(); Statement st = c.createStatement()) {
            for (String t : new String[] {"user", "session", "availability", "review", "payment"}) {
                if (!tableExists(c, t)) {
                    throw new SQLException("Table `" + t + "` not found in the database. Import tutor_match.sql first.");
                }
            }

            // new tables
            st.executeUpdate("CREATE TABLE IF NOT EXISTS `subject` ("
                + "subjectID INT NOT NULL AUTO_INCREMENT, "
                + "subjectName VARCHAR(80) NOT NULL, "
                + "PRIMARY KEY (subjectID), UNIQUE KEY uq_subject_name (subjectName)"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS tutor_subject ("
                + "tutorUserID INT NOT NULL, subjectID INT NOT NULL, "
                + "PRIMARY KEY (tutorUserID, subjectID), "
                + "CONSTRAINT fk_ts_tutor FOREIGN KEY (tutorUserID) REFERENCES `user` (userID) ON DELETE CASCADE, "
                + "CONSTRAINT fk_ts_subject FOREIGN KEY (subjectID) REFERENCES `subject` (subjectID) ON DELETE CASCADE"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci");

            // user: faculty, bio and hourly rate (tutor fee)
            addColumn(c, "user", "faculty", "VARCHAR(80) NULL");
            addColumn(c, "user", "bio", "VARCHAR(500) NULL");
            addColumn(c, "user", "hourlyRate", "DECIMAL(8,2) NOT NULL DEFAULT 0.00");

            // availability: end of the study block (availabilityDate + availabilityTime = start)
            addColumn(c, "availability", "endTime", "TIME NULL");

            // session: end time + status
            addColumn(c, "session", "endTime", "TIME NULL");
            addColumn(c, "session", "status", "VARCHAR(10) NOT NULL DEFAULT 'PENDING'");
            // if the PeerPath upgrade was run before, status is an ENUM - widen it
            if (count(c, "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() "
                    + "AND TABLE_NAME = 'session' AND COLUMN_NAME = 'status' AND DATA_TYPE = 'enum'") > 0) {
                st.executeUpdate("ALTER TABLE `session` MODIFY status VARCHAR(10) NOT NULL DEFAULT 'PENDING'");
                st.executeUpdate("UPDATE `session` SET status = UPPER(status)");
            }

            // payment: how it was paid + receipt reference
            addColumn(c, "payment", "paymentMethod", "VARCHAR(30) NULL");
            addColumn(c, "payment", "reference", "VARCHAR(40) NULL");

            makeAutoIncrement(c, "availability", "availabilityID");
            makeAutoIncrement(c, "session", "sessionID");
            makeAutoIncrement(c, "review", "reviewID");
            makeAutoIncrement(c, "payment", "paymentID");

            // seed data
            if (count(c, "SELECT COUNT(*) FROM `user` WHERE role = 'admin'") == 0) {
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO `user` (role, password, name, email, eduLevel, faculty) VALUES ('admin',?,?,?,?,?)")) {
                    ps.setString(1, PasswordUtil.hash("admin123"));
                    ps.setString(2, "System Admin");
                    ps.setString(3, "admin@studymate.com");
                    ps.setString(4, "Staff");
                    ps.setString(5, "Administration");
                    ps.executeUpdate();
                }
            }
            if (count(c, "SELECT COUNT(*) FROM `subject`") == 0) {
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO `subject` (subjectName) VALUES (?)")) {
                    for (String s : SUBJECTS) {
                        ps.setString(1, s);
                        ps.executeUpdate();
                    }
                }
            }
        }
    }
}
