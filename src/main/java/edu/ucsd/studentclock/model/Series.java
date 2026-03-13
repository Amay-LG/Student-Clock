package edu.ucsd.studentclock.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a series of related assignments within a course.
 */
public class Series {
    private String name;
    private int id;
    private List<Assignment> assignmentList;
    private Course course;
    private int lateDays;

    /**
     * Creates a series with an explicit id.
     *
     * @param name the series name
     * @param id the series id
     * @param course the owning course
     * @param lateDays the number of late days allowed
     */
    public Series(String name, int id, Course course, int lateDays) {
        this.name = name;
        this.id = id;
        this.course = course;
        this.lateDays = lateDays;
        assignmentList = new ArrayList<>();
    }

    /**
     * Creates a series with a default id of 0.
     *
     * @param name the series name
     * @param course the owning course
     * @param lateDays the number of late days allowed
     */
    public Series(String name, Course course, int lateDays) {
        this.name = name;
        this.id = 0;
        this.course = course;
        this.lateDays = lateDays;
        assignmentList = new ArrayList<>();
    }

    public void setAssignments(List<Assignment> input) {
        this.assignmentList = input;
    }

    public void addAssignment(Assignment assignment) {
        assignmentList.add(assignment);
    }

    public List<Assignment> getAssignments() {
        return assignmentList;
    }

    public int getLateDays() {
        return this.lateDays;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Course getCourse() {
        return course;
    }

    @Override
    public String toString() {
        return "Series [name=" + name + ", id=" + id + ", assignmentList=" + assignmentList + ", course="
                + course.getName() + "]";
    }
}
