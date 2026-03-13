package edu.ucsd.studentclock.model;

import java.util.List;
import java.util.ArrayList;

public class Course {
    
    private String name;
    private int id;
    private List<Assignment> assignmentList;
    private List<Series> seriesList;



    public Course(String name){
        this.name = name;
        this.id = 0;

        assignmentList = new ArrayList<Assignment>();
        seriesList = new ArrayList<Series>();
    }

    public Course(String name, int id){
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
        System.out.println("DEBUG Course.setAssignments: Setting " + input.size() + " assignments for course " + this.name);
        this.assignmentList = input;
        System.out.println("DEBUG Course.setAssignments: assignmentList.size() is now " + this.assignmentList.size());     
    }


    public void addAssignment(Assignment assignment){
        assignmentList.add(assignment);
    }

    public void removeAssignment(Assignment assignment) {
        assignmentList.remove(assignment);
    }

    public void addSeries(Series series){
        seriesList.add(series);
    }


    @Override
    public String toString() {
        return "Course [name=" + name + ", id=" + id + ", assignmentList=" + assignmentList + ", seriesList="
                + seriesList + "]";
    }
}
