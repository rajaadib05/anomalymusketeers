package com.studymate.util;

import java.io.IOException;
import java.net.URLEncoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class Util {

    /** Choices for the "education level" (user.eduLevel) dropdowns. */
    public static final java.util.List<String> EDU_LEVELS = java.util.Collections.unmodifiableList(
            java.util.Arrays.asList("Foundation", "Diploma", "Bachelor's Degree", "Master's Degree", "PhD", "Other"));

    /** Payment methods offered on the payment page. */
    public static final java.util.List<String> PAY_METHODS = java.util.Collections.unmodifiableList(
            java.util.Arrays.asList("Credit/Debit Card", "Online Banking", "E-Wallet"));

    /** Rounds to 2 decimal places (money). */
    public static double money(double v) {
        return Math.round(v * 100.0) / 100.0;
    }


    public static int toInt(String s, int def) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return def;
        }
    }

    public static String trim(String s) {
        return s == null ? "" : s.trim();
    }

    /** Post/Redirect/Get helper: redirects to a path and shows a message on the next page. */
    public static void redirect(HttpServletRequest req, HttpServletResponse resp,
                                String path, String msg, boolean error) throws IOException {
        StringBuilder url = new StringBuilder(req.getContextPath()).append(path);
        if (msg != null) {
            url.append(path.contains("?") ? "&" : "?")
               .append("msg=").append(URLEncoder.encode(msg, "UTF-8"))
               .append("&err=").append(error ? "1" : "0");
        }
        resp.sendRedirect(url.toString());
    }
}
