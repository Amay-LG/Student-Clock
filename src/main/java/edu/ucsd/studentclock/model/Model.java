package edu.ucsd.studentclock.model;

import edu.ucsd.studentclock.repository.Repository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class Model {
    private Repository repo;
    
    public Model(Repository repo) {
        this.repo = repo;
    }

    public boolean addCourse(Course course) {
        int newId = repo.addCourse(course);

        if (newId == -1) {
            return false;
        }

        course.setId(newId);
        return true;
    }

    public Course getCourseById(int id) {
        return repo.getCourseById(id);
    }

    public List<Course> getCourses() {
        return repo.getCourses();
    }

    public void deleteCourse(Course course) {
        repo.deleteCourse(course.getId());
    }

    public boolean validateAssignmentDate(Assignment assignment) {
        LocalDateTime start = LocalDateTime.parse(assignment.getStartDate());
        LocalDateTime end = LocalDateTime.parse(assignment.getEndDate());

        return start.isBefore(end);
    }

    public boolean addAssignment(Assignment assignment, Integer seriesId, int courseId) {
        if (!validateAssignmentDate(assignment)) {
            return false;
        }

        int newId = repo.addAssignment(assignment, seriesId, courseId);
        
        if (newId == -1) {
            return false;
        }

        assignment.setId(newId);
        return true;
    }

    public int getWeeklyHours() {
        return repo.getWeeklyHours();
    }

    public void setWeeklyHours(int hours) {
        repo.setWeeklyHours(hours);
    }
    public void addAssignment(Assignment assignment, Series series, Course course) {
        assignment.setId(repo.addAssignment(assignment, series.getId(), course.getId()));
        course.addAssignment(assignment);  // ← Add this line!
    }

    public Assignment getAssignmentById(int assignId){
        return repo.getAssignmentById(assignId);
    }

    public List<Assignment> getAssignments() {
        return repo.getAssignments();
    }

    public boolean addSeries(Series series, int courseId) {
        int newId = repo.addSeries(series, courseId);

        if (newId == -1) {
            return false;
        }

        series.setId(newId);
        return true;
    }

    public void setAssignmentDoneStatus(Assignment assignment, boolean isDone) {
        assignment.setDoneStatus(isDone);
        repo.updateAssignmentDoneStatus(assignment.getId(), isDone);
    }

    public void deleteAssignment(Assignment assignment) {
        repo.deleteAssignment(assignment.getId());
    }

    public boolean addSeries(Series series, Course course) {
        int newId = repo.addSeries(series, course.getId());

        if (newId == -1) {
            return false;
        }

        series.setId(newId);
        return true;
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

    public void addTimeEntry(TimeEntry entry) {
        System.out.print("Adding entry: " + entry.getDurationMins() + " for assignment, " + entry.getAssignment().getName());
        repo.addTimeEntry(entry);
        Assignment assignment = entry.getAssignment();
        assignment.addMinutes(entry.getDurationMins());

    }

    public List<TimeEntry> getTimeEntriesByAssignment(int assignmentId) {
        return repo.getTimeEntriesByAssignment(assignmentId);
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
