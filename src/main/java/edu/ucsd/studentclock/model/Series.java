package edu.ucsd.studentclock.model;

import java.util.List;
import java.util.ArrayList;

public class Series {
    private String name;
    private int id;
    private List<Assignment> assignmentList;
    private Course course;
    private int lateDays;

    public Series(String name, int id, Course course, int lateDays){
        this.name = name;
        this.id = id;
        this.course = course;
        this.lateDays = lateDays;

        assignmentList = new ArrayList<Assignment>();
    }


    public Series(String name, Course course, int lateDays){
        this.name = name;
        this.id = 0;
        this.course = course;
        this.lateDays = lateDays;

        assignmentList = new ArrayList<Assignment>();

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
        return "Series [name=" + name + ", id=" + id + ", assignmentList=" + assignmentList + ", course=" + course.getName()
                + "]";
    }
}
