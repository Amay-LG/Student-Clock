package edu.ucsd.studentclock.model;

import java.util.List;
import java.util.ArrayList;

public class Course {
    
    private String name;
    private int id;
    private List<Assignment> assignmentList;
    private List<Series> seriesList;

    public Course(int id, String name){
        this.name = name;
        this.id = id;

        assignmentList = new ArrayList<Assignment>();
        seriesList = new ArrayList<Series>();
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

    public void setSeries(List<Series> input){
        this.seriesList = input;
    }

    public List<Series> getSeries() {
        return seriesList;
    }

    public void setAssignments(List<Assignment> input) {
        this.assignmentList = input;
    }

    public void addAssignment(Assignment assignment){
        assignmentList.add(assignment);
    }

    public void addSeries(Series series){
        seriesList.add(series);
    }
}
