package com.studymate.model;

public class Stat implements java.io.Serializable {
    private String label;
    private double value;
    private int percent;

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    public double getValue() { return value; }
    public void setValue(double value) { this.value = value; }
    public int getPercent() { return percent; }
    public void setPercent(int percent) { this.percent = percent; }
}
