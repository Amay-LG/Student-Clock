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

    public void setAssignments(List<Assignment> input) {
        this.assignmentList = input;
    }

    public void addAssignment(Assignment assignment) {
        assignmentList.add(assignment);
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

}
