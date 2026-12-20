package com.studymate.model;

import java.util.ArrayList;
import java.util.List;

/** One cell of the month calendar. day == 0 means an empty filler cell. */
public class CalendarDay implements java.io.Serializable {
    private int day;
    private String dateKey;      // yyyy-MM-dd
    private boolean inMonth;
    private boolean today;
    private boolean past;
    private List<Booking> sessions = new ArrayList<Booking>();

    public int getDay() { return day; }
    public void setDay(int day) { this.day = day; }
    public String getDateKey() { return dateKey; }
    public void setDateKey(String dateKey) { this.dateKey = dateKey; }
    public boolean isInMonth() { return inMonth; }
    public void setInMonth(boolean inMonth) { this.inMonth = inMonth; }
    public boolean isToday() { return today; }
    public void setToday(boolean today) { this.today = today; }
    public boolean isPast() { return past; }
    public void setPast(boolean past) { this.past = past; }
    public List<Booking> getSessions() { return sessions; }
    public void setSessions(List<Booking> sessions) { this.sessions = sessions; }
}
