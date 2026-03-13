package edu.ucsd.studentclock.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a course and its associated assignments and series.
 */
public class Course {
    private String name;
    private int id;
    private List<Assignment> assignmentList;
    private List<Series> seriesList;

    /**
     * Creates a course with a default id of 0.
     *
     * @param name the course name
     */
    public Course(String name) {
        this.name = name;
        this.id = 0;
        assignmentList = new ArrayList<>();
        seriesList = new ArrayList<>();
    }

    /**
     * Creates a course with the given id.
     *
     * @param name the course name
     * @param id the course id
     */
    public Course(String name, int id) {
        this.name = name;
        this.id = id;
        assignmentList = new ArrayList<>();
        seriesList = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public List<Assignment> getAssignments() {
        return assignmentList;
    }

    public void setSeries(List<Series> input) {
        this.seriesList = input;
    }

    public List<Series> getSeries() {
        return seriesList;
    }

    public void setAssignments(List<Assignment> input) {
        this.assignmentList = input;
    }

    public void addAssignment(Assignment assignment) {
        assignmentList.add(assignment);
    }

    public void removeAssignment(Assignment assignment) {
        assignmentList.remove(assignment);
    }

    public void addSeries(Series series) {
        seriesList.add(series);
    }

    @Override
    public String toString() {
        return "Course [name=" + name + ", id=" + id + ", assignmentList=" + assignmentList + ", seriesList="
                + seriesList + "]";
    }
}
