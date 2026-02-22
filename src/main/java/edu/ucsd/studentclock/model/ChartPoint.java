package edu.ucsd.studentclock.model;

import java.time.LocalDateTime;

public class ChartPoint {
    private LocalDateTime date; // x
    private double hours; // y
    private int courseId; // Probably going to be course id for now
    private boolean start; // true if point = start time, false if point = end time

    public ChartPoint(LocalDateTime date, double hours, int courseId, boolean start) {
        this.date = date;
        this.hours = hours;
        this.courseId = courseId;
        this.start = start;
    }

    public LocalDateTime getDate() {
        return date;
    }

    // This just refers to the y axis value
    public double getHours() {
        return hours;
    }

    // We could use courseId to color-code lines
    public int getCourseId() {
        return courseId;
    }

    public boolean getStart() {
        return start;
    }
}
