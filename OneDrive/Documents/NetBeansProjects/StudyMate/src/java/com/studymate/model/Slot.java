package com.studymate.model;

public class Slot implements java.io.Serializable {
    private int availId;
    private java.sql.Date date;
    private java.sql.Time startTime;
    private java.sql.Time endTime;

    public int getAvailId() { return availId; }
    public void setAvailId(int availId) { this.availId = availId; }
    public java.sql.Date getDate() { return date; }
    public void setDate(java.sql.Date date) { this.date = date; }
    public java.sql.Time getStartTime() { return startTime; }
    public void setStartTime(java.sql.Time startTime) { this.startTime = startTime; }
    public java.sql.Time getEndTime() { return endTime; }
    public void setEndTime(java.sql.Time endTime) { this.endTime = endTime; }
}
