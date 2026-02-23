package edu.ucsd.studentclock.model;

import java.time.Instant;

public class TimeEntry implements Comparable<TimeEntry> {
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

    public int compareTo(TimeEntry t) {
        // Compare by start date
        if (this.startTime.equals("Tnull:null:00Z") || t.getStartTime().equals("Tnull:null:00Z")) {
            System.out.println("DEBUG: TimeEntry.compareTo: Start time: " + this.startTime);
            return 0;
        }
        Instant st = parseDate(this.startTime);
        Instant otherSt = parseDate(t.getStartTime());
        return st.compareTo(otherSt);
    }

    // Copied from model layer
    private Instant parseDate(String date) {
        if (!date.endsWith("Z")) date = date + "Z";
        return Instant.parse(date);
    }
}
