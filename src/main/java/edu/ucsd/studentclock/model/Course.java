package edu.ucsd.studentclock.model;

import java.util.List;
import java.util.ArrayList;

public class Course {
    
    private String name;
    private int id;
    private List<Assignment> assignmentList;
    private List<Series> seriesList;

    public Course(String name, int id){
        this.name = name;
        this.id = id;

        assignmentList = new ArrayList<Assignment>();
        seriesList = new ArrayList<Series>();
    }

    public Course(String name){
        this.name = name;
        this.id = 0;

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

    public List<Series> getSeries() {
        return seriesList;
    }

    public void addAssignment(Assignment assignment){
        assignmentList.add(assignment);
    }

    public void setAssignments(List<Assignment> assignments) {
        for (Assignment assignment : assignments) {
            assignmentList.add(assignment);
        }
    }

    public void addSeries(Series series){
        seriesList.add(series);
    }

    public void setSeries(List<Series> seriesList) {
        for (Series series : seriesList) {
            this.seriesList.add(series);
        }
    }

    @Override
    public String toString() {
        return "Course [name=" + name + ", id=" + id + ", assignmentList=" + assignmentList + ", seriesList="
                + seriesList + "]";
    }
}
