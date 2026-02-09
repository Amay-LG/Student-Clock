package edu.ucsd.studentclock.model;

import java.util.List;

import edu.ucsd.studentclock.repository.*;

public class Model {
    private Repository repo;
    
    public Model(Repository repo){
        this.repo = repo;
    }

    public void addCourse(Course course) {
        repo.addCourse(course);
    }

    public List<Course> getCourses() {
        return repo.getCourses();
    }

    public void deleteCourse(Course course) {
        repo.deleteCourse(course.getId());
    }

    public void addAssignment(Assignment assignment, Series series, Course course) {
        repo.addAssignment(assignment, series.getId(), course.getId());
    }

    public List<Assignment> getAssignments() {
        return repo.getAssignments();
    }

    public void deleteAssignment(int assignId) {
        repo.deleteAssignment(assignId);
    }

    public void addSeries(Series series, Course course) {
        repo.addSeries(series, course.getId());
    }

    public List<Series> getSeries() {
        return repo.getSeries();
    }

    public void deleteSeries(int seriesId) {
        repo.deleteSeries(seriesId);
    }


    //TODO: 
    public int studyHrsRemaining() {
        return 0;
    }

    //TODO:
    public int behindSchedule(Assignment assignment) {
        return 0;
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