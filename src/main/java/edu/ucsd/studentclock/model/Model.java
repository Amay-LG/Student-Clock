package edu.ucsd.studentclock.model;

import java.util.List;

import edu.ucsd.studentclock.repository.*;

public class Model {
    private ExampleRepository /* TODO: */ repo;
    
    public Model(/* TODO: */ExampleRepository repo){
        this.repo = repo;
    }

    public void addCourse(){
        repo.addCourse();
    }

    public List<Course> getCourses() {
        return repo.getCourses();
    }

    public void addAssignment(Assignment assignment) {
        repo.addAssignment(assignment);
    }

    public void deleteAssignment(int assignId) {
        repo.deleteAssignment(assignId);
    }

    public void addSeries(Series series) {
        repo.addSeries(series);
    }

    public void deleteSeries(int seriesId) {
        repo.deleteSeries(seriesId);
    }


    //TODO: 
    public int studyHrsRemaining() {
        
    }

    //TODO:
    public int behindSchedule(Assignment assignment) {

    }

    /*
     * I was thinking of adding a few more methods
     * 
     * public int getWeeklyHours()
     * public int setWeeklyHours()
     * public int updateStudyHrsRemaining(int hoursStudied)
     * public int getStudyHrsRemaining()
     * 
     */
}