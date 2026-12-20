-- ============================================================================
-- StudyMate upgrade for the `tutor_match` database (MySQL 8 / 5.7)
-- OPTIONAL: StudyMate runs these steps by itself the first time it starts.
-- Use this file only if you prefer to upgrade the database by hand.
-- Run it ONCE, right after importing tutor_match.sql. It only ADDS things:
-- your existing tables, columns and rows are kept.
-- ============================================================================
USE tutor_match;

-- 1) AUTO_INCREMENT on the primary keys (the dump only has it on user.userID)
ALTER TABLE availability MODIFY availabilityID INT NOT NULL AUTO_INCREMENT;
ALTER TABLE `session`    MODIFY sessionID      INT NOT NULL AUTO_INCREMENT;
ALTER TABLE review       MODIFY reviewID       INT NOT NULL AUTO_INCREMENT;
ALTER TABLE payment      MODIFY paymentID      INT NOT NULL AUTO_INCREMENT;

-- 2) user: faculty, bio and the tutor's hourly rate (fee per hour, RM)
ALTER TABLE `user`
    ADD COLUMN faculty    VARCHAR(80)  NULL,
    ADD COLUMN bio        VARCHAR(500) NULL,
    ADD COLUMN hourlyRate DECIMAL(8,2) NOT NULL DEFAULT 0.00;

-- 3) availability: end of the study block (availabilityDate + availabilityTime = start)
ALTER TABLE availability ADD COLUMN endTime TIME NULL;

-- 4) session: end time and status (PENDING / APPROVED / COMPLETED / CANCELLED)
ALTER TABLE `session`
    ADD COLUMN endTime TIME NULL,
    ADD COLUMN status  VARCHAR(10) NOT NULL DEFAULT 'PENDING';

-- 5) payment: how it was paid + receipt reference
ALTER TABLE payment
    ADD COLUMN paymentMethod VARCHAR(30) NULL,
    ADD COLUMN reference     VARCHAR(40) NULL;

-- 6) subjects a tutor can teach
CREATE TABLE IF NOT EXISTS `subject` (
    subjectID   INT NOT NULL AUTO_INCREMENT,
    subjectName VARCHAR(80) NOT NULL,
    PRIMARY KEY (subjectID),
    UNIQUE KEY uq_subject_name (subjectName)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS tutor_subject (
    tutorUserID INT NOT NULL,
    subjectID   INT NOT NULL,
    PRIMARY KEY (tutorUserID, subjectID),
    CONSTRAINT fk_ts_tutor   FOREIGN KEY (tutorUserID) REFERENCES `user` (userID)    ON DELETE CASCADE,
    CONSTRAINT fk_ts_subject FOREIGN KEY (subjectID)   REFERENCES `subject` (subjectID) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT IGNORE INTO `subject` (subjectName) VALUES
 ('Mathematics'), ('Physics'), ('Chemistry'), ('Programming'),
 ('Database Systems'), ('Statistics'), ('Accounting'), ('English');
-- The admin account (admin@studymate.com / admin123) is created by the application on first start.
