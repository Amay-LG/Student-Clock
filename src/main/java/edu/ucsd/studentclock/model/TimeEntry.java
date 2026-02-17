package edu.ucsd.studentclock.model;

public class TimeEntry {
    private int id;
    private Assignment assignment;
    private double durationMins;
    private String createdAt;
    private int isManual;
    private String startTime;
    private String endTime;

    public TimeEntry(
        int id, 
        Assignment assignment, 
        double durationMins,
        String createdAt,
        int isManual,
        String startTime,
        String endTime
    ) {
        this.id = id;
        this.assignment = assignment;
        this.durationMins = durationMins;
        this.createdAt = createdAt;
        this.isManual = isManual;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public int getId() { 
        return id; 
    }

    public Assignment getAssignment() { 
        return assignment; 
    }

    public double getDurationMins() {
        return durationMins; 
    }

    public String getCreatedAt() { 
        return createdAt; 
    }

    public int isManual() { 
        return isManual; 
    }

    public String getStartTime() { 
        return startTime; 
    }

    public String getEndTime() { 
        return endTime; 
    }
}
