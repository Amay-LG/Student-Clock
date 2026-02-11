package edu.ucsd.studentclock.model;

import java.util.List;
import java.util.ArrayList;

public class Series {
    private String name;
    private int id;
    private List<Assignment> assignmentList;
    private Course course;

    public Series(String name, int id, Course course){
        this.name = name;
        this.id = id;
        this.course = course;

        assignmentList = new ArrayList<Assignment>();
    }

    public Series(String name, Course course){
        this.name = name;
        this.id = 0;
        this.course = course;

        assignmentList = new ArrayList<Assignment>();
    }

    public void addAssignment(Assignment assignment) {
        assignmentList.add(assignment);
    }

    public List<Assignment> getAssignments() {
        return assignmentList;
    }

    public void setAssignments(List<Assignment> assignments) {
        for (Assignment assignment : assignments) {
            assignmentList.add(assignment);
        }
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
