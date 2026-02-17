package edu.ucsd.studentclock.model;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

public class Assignment {
    private String name;
    private int id;
    private String startDate;
    private String endDate;
    private String lateDate;
    private boolean isDone;
    private Series series;
    private Course course;
    private int status; // shown as a percentage
    private double totalMinutesWorked = 0;
    private int estimatedHours; // estimated hours to complete this assignment 


  public Assignment(
      String name,
      int id,
      String startDate,
      String endDate,
      String late_date,
      boolean isDone,
      Series series,
      Course course,
      int estimatedHours){ 
            this.name = name;
            this.id = id;
            this.startDate = startDate;
            this.endDate = endDate;
            this.lateDate = late_date;
            this.isDone = isDone;
            this.series = series;
            this.course = course;
            this.status = 0;
            // Status is calculated by model, no need to initialize here
            // Maybe use -1 to mark as done?
            this.estimatedHours = estimatedHours;
    }

  public Assignment(
      String name,
      String startDate,
      String endDate,
      String late_date,
      boolean isDone,
      Series series,
      Course course,
      int estimatedHours){
            this.name = name;
            this.id = 0;
            this.startDate = startDate;
            this.endDate = endDate;
            this.lateDate = late_date;
            this.isDone = isDone;
            this.series = series;
            this.course = course;
            this.estimatedHours = estimatedHours;
    }

    public void addMinutes(double minutes) {
        this.totalMinutesWorked += minutes;
    }

    public double getTotalMinutesWorked() {
        return totalMinutesWorked;
    }

    public int getTotalHoursWorked() {
        return (int)(totalMinutesWorked / 60);
    }

    public int getRemainingMinutes() {
        return (int)(totalMinutesWorked % 60);
    }

    public void setLateDays(int lateDays) {

        if (lateDays <= 0) {
            this.lateDate = null; 
            return; 
        } 

        String endDate = getEndDate();
        Instant date;
        if (!endDate.endsWith("Z")) endDate = endDate + "Z";
        date = Instant.parse(endDate);
        this.lateDate = date.plus(lateDays, ChronoUnit.DAYS).toString();
    }

    public String getName() {
        return name;
    }

    public int getId() {
        return id;
    }

    public void setId(int id){
        this.id = id;
    }

    public String getStartDate() {
        return startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public String getLateDate() {
        return lateDate;
    }

    public Series getSeries() {
        return series;
    }

    public Course getCourse() {
        return course;
    }

    public int getStatus() {
        return status;
    }

    public int getEstimatedHours() {
      return estimatedHours;
    }

    public void setStatus(int p) {
        this.status = p;
    }
    
    public boolean isDone() {
        return isDone;
    }

    public void setDoneStatus(boolean isDone) {
        this.isDone = isDone;
    }

    @Override
    public String toString() {
        return "Assignment [name=" + name + ", id=" + id + ", startDate=" + startDate + ", endDate=" + endDate
                + ", lateDate=" + lateDate + ", isDone=" + isDone + ", series=" + (series == null ? "None" : series.getName()) + ", course=" + course.getName() + "]";
    }

    public int getHoursWorked() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getHoursWorked'");
    }
}
