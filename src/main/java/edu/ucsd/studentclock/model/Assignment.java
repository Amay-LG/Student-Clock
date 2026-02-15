package edu.ucsd.studentclock.model;

public class Assignment {
    private String name;
    private int id;
    private String startDate;
    private String endDate;
    private String lateDate;
    private Series series;
    private Course course;
    private int status; // shown as a percentage

    public Assignment(
        String name,
        int id,
        String startDate,
        String endDate,
        String lateDate,
        Series series,
        Course course){
            this.name = name;
            this.id = id;
            this.startDate = startDate;
            this.endDate = endDate;
            this.lateDate = lateDate;
            this.series = series;
            this.course = course;
            // Status = percent behind
            // Maybe use -1 to mark as done?
            this.status = 75; 
    }

    public String getName() {
        return name;
    }

    public int getID() {
        return id;
    }

    public void setID(int id){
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
        status = p;
    }
}
