package edu.ucsd.studentclock.model;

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


    public Assignment(
        String name,
        int id,
        String startDate,
        String endDate,
        String lateDate,
        boolean isDone,
        Series series,
        Course course){
            this.name = name;
            this.id = id;
            this.startDate = startDate;
            this.endDate = endDate;
            this.lateDate = lateDate;
            this.isDone = isDone;
            this.series = series;
            this.course = course;
            // Status = percent behind
            // Maybe use -1 to mark as done?
            this.status = 75; 
    }

    public Assignment(
        String name,
        String startDate,
        String endDate,
        String lateDate,
        boolean isDone,
        Series series,
        Course course){
            this.name = name;
            this.id = 0;
            this.startDate = startDate;
            this.endDate = endDate;
            this.lateDate = lateDate;
            this.isDone = isDone;
            this.series = series;
            this.course = course;
    }

    public void addMinutes(double minutes) {
        this.totalMinutesWorked += minutes;
    }

    public double getTotalMinutesWorked() {
        return totalMinutesWorked;
    }

    public int getTotalHours() {
        return (int)(totalMinutesWorked / 60);
    }

    public int getRemainingMinutes() {
        return (int)(totalMinutesWorked % 60);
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
}
