package edu.ucsd.studentclock.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import edu.ucsd.studentclock.repository.*;

public class Model {
    private Repository repo;
    
    public Model(Repository repo){
        this.repo = repo;
    }

    public boolean addCourse(Course course) {
        // Check if course name already exists
        List<Course> courses = repo.getCourses();
        boolean found = false;
        if (courses != null) {
            for (Course c : courses) {
                if (c.getName().equals(course.getName())) {
                    found = true;
                    break;
                }
            }
        }
        if (!found) {
            repo.addCourse(course);
            return true;
        }
        return false;
    }

    public Course getCourseById(int id) {
        return repo.getCourseById(id);
    }

    public List<Course> getCourses() {
        return repo.getCourses();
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
        repo.addAssignment(assignment, seriesId, courseId);
        return true;

    }

    public void deleteAssignment(int assignId) {
        repo.deleteAssignment(assignId);
    }

    public void addSeries(Series series, int courseId) {
        repo.addSeries(series, courseId);
    }

    public void deleteSeries(int seriesId) {
        repo.deleteSeries(seriesId);
    }


    //TODO: For iteration 2...
    // public int studyHrsRemaining() {
        
    // }
    // public int behindSchedule(Assignment assignment) {

    // }

    public int getWeeklyHours() {
        return repo.getWeeklyHours();
    }

    public void setWeeklyHours(int hours) {
        repo.setWeeklyHours(hours);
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