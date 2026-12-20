# StudyMate - Academic Peer Mentoring (MySQL `tutor_match`)
NetBeans 8.2 "Java Web > Web Application" (Ant) project. GlassFish 4.1.1, Java EE 7 Web,
Servlet + JSP/JSTL + JavaBean + JDBC, **MySQL** (your tutor_match database), CSS, a little JavaScript.

## 1. Database
1. In MySQL / phpMyAdmin create an empty database named `tutor_match` (utf8mb4_unicode_ci).
2. Import `database/tutor_match.sql` (your original dump) into it.
3. That is all. When StudyMate starts it **adds what it needs** (extra columns, `subject`,
   `tutor_subject`, AUTO_INCREMENT, admin account, subjects). Existing data is kept.
   (Prefer to do it by hand? Run `database/tutor_match_upgrade.sql` once instead.)
4. Open `src/java/com/studymate/util/DBUtil.java` and set `URL`, `USER`, `PASS` for your MySQL.

## 2. Run (NetBeans 8.2)
1. File > Open Project > select the StudyMate folder.
2. Properties > Run: Server = GlassFish 4.1.1, Java EE Version = Java EE 7 Web.
3. Project > Libraries > make sure **MySQL JDBC Driver** is listed (Add Library if not).
4. Start MySQL, then Run the project: http://localhost:8080/StudyMate/

Admin login: admin@studymate.com / admin123. Register tutors and students yourself.

## 3. What is new
- **Payments**: a tutor sets an hourly rate (My Profile). After the tutor approves a session the
  student pays from My Bookings (Pay now -> card / online banking / e-wallet, demo gateway, nothing is
  charged, card details are never stored). Fee = hourly rate x session hours, saved in the `payment`
  table with a receipt reference. Payments page: student = payments made, tutor = earnings
  (there is no payments page for the admin). Free tutors (RM 0.00) need no payment.
- **My Profile (edit profile)** for every role: name, email, contact number, education level,
  faculty and change password. Tutors also edit hourly rate, bio and subjects.

## 4. Sidebar menus
Student: Dashboard, My Bookings, Find Tutors, Payments, My Profile
Tutor:   Dashboard, Manage Bookings, Availability, Payments, My Profile
Admin:   Dashboard, Reviews, My Profile
Every Dashboard shows the Overview; tutors and students also get the month calendar.

## 5. How the app uses your tables
| Table | Used for |
|-------|----------|
| user | all accounts (role student / tutor / admin), contactNo, eduLevel, avgRate (kept up to date from reviews) + new faculty, bio, hourlyRate |
| availability | tutor study blocks (availabilityDate + availabilityTime = start, new endTime) |
| session | bookings (sessionDate + sessionTime = start, subjectName, new endTime + status) |
| review | session ratings (comment, rating) |
| payment | session payments (paymentDate, totalPayment, new paymentMethod + reference) |

## Troubleshooting
- "Could not initialise database" in the GlassFish log: MySQL is not running, wrong URL/USER/PASS,
  or tutor_match.sql was not imported.
- "Unable to load authentication plugin caching_sha2_password": NetBeans' bundled driver is old.
  Put a Connector/J 8.x jar in `web/WEB-INF/lib`, or create a MySQL user with mysql_native_password.
- If NetBeans cannot open the project, create a new Web Application named StudyMate and copy
  `src/java/com` and the contents of `web/` into it.
