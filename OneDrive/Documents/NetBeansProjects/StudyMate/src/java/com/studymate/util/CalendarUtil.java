package com.studymate.util;

import com.studymate.model.Booking;
import com.studymate.model.CalendarDay;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.*;
import javax.servlet.http.HttpServletRequest;

/**
 * Builds the month calendar (Monday first) and the "upcoming sessions" list
 * for the student and tutor pages. Month is chosen with ?month=yyyy-MM.
 */
public class CalendarUtil {

    public static void populate(HttpServletRequest req, List<Booking> bookings) {
        Calendar now = Calendar.getInstance();
        int year = now.get(Calendar.YEAR);
        int month = now.get(Calendar.MONTH) + 1;

        String m = Util.trim(req.getParameter("month"));
        if (m.matches("\\d{4}-\\d{2}")) {
            int y = Integer.parseInt(m.substring(0, 4));
            int mo = Integer.parseInt(m.substring(5, 7));
            if (y >= 2000 && y <= 2100 && mo >= 1 && mo <= 12) {
                year = y;
                month = mo;
            }
        }

        String todayKey = new Date(System.currentTimeMillis()).toString();

        // group the non-cancelled sessions by date
        Map<String, List<Booking>> byDate = new HashMap<String, List<Booking>>();
        for (Booking b : bookings) {
            if ("CANCELLED".equals(b.getStatus())) {
                continue;
            }
            String key = b.getDate().toString();
            List<Booking> l = byDate.get(key);
            if (l == null) {
                l = new ArrayList<Booking>();
                byDate.put(key, l);
            }
            l.add(b);
        }
        for (List<Booking> l : byDate.values()) {
            Collections.sort(l, new Comparator<Booking>() {
                public int compare(Booking a, Booking b) {
                    return a.getStartTime().compareTo(b.getStartTime());
                }
            });
        }

        Calendar first = Calendar.getInstance();
        first.clear();
        first.set(year, month - 1, 1);
        int lead = (first.get(Calendar.DAY_OF_WEEK) + 5) % 7;   // Monday = 0
        int days = first.getActualMaximum(Calendar.DAY_OF_MONTH);

        List<CalendarDay> cells = new ArrayList<CalendarDay>();
        for (int i = 0; i < lead; i++) {
            cells.add(new CalendarDay());
        }
        for (int d = 1; d <= days; d++) {
            CalendarDay c = new CalendarDay();
            c.setDay(d);
            c.setInMonth(true);
            c.setDateKey(String.format("%04d-%02d-%02d", year, month, d));
            c.setToday(c.getDateKey().equals(todayKey));
            c.setPast(c.getDateKey().compareTo(todayKey) < 0);
            List<Booking> l = byDate.get(c.getDateKey());
            if (l != null) {
                c.setSessions(l);
            }
            cells.add(c);
        }
        while (cells.size() % 7 != 0) {
            cells.add(new CalendarDay());
        }

        Calendar prev = (Calendar) first.clone();
        prev.add(Calendar.MONTH, -1);
        Calendar next = (Calendar) first.clone();
        next.add(Calendar.MONTH, 1);
        SimpleDateFormat ym = new SimpleDateFormat("yyyy-MM", Locale.ENGLISH);

        // upcoming = pending/approved sessions from today on, soonest first (max 6)
        List<Booking> upcoming = new ArrayList<Booking>();
        for (Booking b : bookings) {
            boolean live = "PENDING".equals(b.getStatus()) || "APPROVED".equals(b.getStatus());
            if (live && b.getDate().toString().compareTo(todayKey) >= 0) {
                upcoming.add(b);
            }
        }
        Collections.sort(upcoming, new Comparator<Booking>() {
            public int compare(Booking a, Booking b) {
                int c = a.getDate().compareTo(b.getDate());
                return c != 0 ? c : a.getStartTime().compareTo(b.getStartTime());
            }
        });
        if (upcoming.size() > 6) {
            upcoming = new ArrayList<Booking>(upcoming.subList(0, 6));
        }

        req.setAttribute("calTitle", new SimpleDateFormat("MMMM yyyy", Locale.ENGLISH).format(first.getTime()));
        req.setAttribute("calPrev", ym.format(prev.getTime()));
        req.setAttribute("calNext", ym.format(next.getTime()));
        req.setAttribute("calNow", ym.format(now.getTime()));
        req.setAttribute("calDays", cells);
        req.setAttribute("calBase", req.getServletPath());
        req.setAttribute("upcoming", upcoming);
    }
}
