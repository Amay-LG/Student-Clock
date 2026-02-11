package edu.ucsd.studentclock.model;

import java.util.List;

import edu.ucsd.studentclock.repository.*;

public class Model {
    private Repository repo;
    
    public Model(Repository repo){
        this.repo = repo;
    }

    public void addCourse(Course course) {
        course.setId(repo.addCourse(course));
    }

    public List<Course> getCourses() {
        return repo.getCourses();
    }

    public void deleteCourse(Course course) {
        repo.deleteCourse(course.getId());
    }

    public void addAssignment(Assignment assignment, Series series, Course course) {
        assignment.setId(repo.addAssignment(assignment, series.getId(), course.getId()));
    }

    public List<Assignment> getAssignments() {
        return repo.getAssignments();
    }

    public void deleteAssignment(Assignment assignment) {
        repo.deleteAssignment(assignment.getId());
    }

    public void addSeries(Series series, Course course) {
        series.setId(repo.addSeries(series, course.getId()));
    }

    public List<Series> getSeries() {
        return repo.getSeries();
    }

    public void deleteSeries(Series series) {
        repo.deleteSeries(series.getId());
    }


    //TODO: 
    public int studyHrsRemaining() {
        return 0;
    }

    //TODO:
    public int behindSchedule(Assignment assignment) {
        return 0;
    }

    public void clearData() {
        repo.clearData();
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