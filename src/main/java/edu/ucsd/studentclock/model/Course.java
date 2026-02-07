package edu.ucsd.studentclock.model;

import java.util.*;

public class Course {
    private String name;
    private int id;
    private List<Assignment> assignments;
    private List<Series> series;

    public Course(String name, int id) {
        this.name = name;
        this.id = id;
    }

    public int getId() {
        return this.id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public List<Assignment> getAssignments() {
        return this.assignments;
    }

    public boolean addAssignment(Assignment a) {
        this.assignments.add(a);
        return false;
    }

    public List<Series> getSeries() {
        return this.series;
    }

    public boolean addSeries(Series s) {
        this.series.add(s);
        return false;
    }
}
