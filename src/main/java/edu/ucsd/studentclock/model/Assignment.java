package edu.ucsd.studentclock.model;

import java.time.*;

public class Assignment {
    private String name;
    private int id;
    private String startDate;
    private String endDate;
    private String lateDate;
    private Series series;
    private Course course;

    public Assignment(int id, String startDate, String endDate, String lateDate) {
        this.id = id;
        this.startDate = startDate;
        this.endDate = endDate;
        this.lateDate = lateDate;
    }

    public String getName() {
        return this.name;
    }

    public int getId() {
        return this.id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDateTime getStartDate() {
        return null;
    }

    public LocalDateTime getEndDate() {
        return null;
    }

    public LocalDateTime getLateDate() {
        return null;
    }

    public Series getSeries() {
        return this.series;
    }

    public Course getCourse() {
        return this.course;
    }
}
