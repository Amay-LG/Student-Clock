package edu.ucsd.studentclock.model;

import edu.ucsd.studentclock.repository.Repository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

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

    private Instant parseDate(String date) {
        if (!date.endsWith("Z")) date = date + "Z";
        return Instant.parse(date);
    }

    public boolean validateAssignmentDate(Assignment assignment) {
        Instant start = parseDate(assignment.getStartDate());
        Instant end = parseDate(assignment.getEndDate());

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
        Integer seriesID = null;
        if (series != null) { 
            seriesID = series.getId();
        }
        assignment.setId(repo.addAssignment(assignment, seriesID, course.getId()));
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

    public List<TimeEntry> getTotalTimeEntries() {
        return repo.getTotalTimeEntries();
    }

    public double getTotalAssignmentTime() {
        return repo.getTotalAssignmentTime();
    }


    private long subtractDate(String endDate, String startDate){
        Instant end = parseDate(endDate);
        Instant start = parseDate(startDate);

        return ChronoUnit.DAYS.between(end, start);
    }

    //This is the main logic, the missing methods are not yet implemented
    public double getPriority(Assignment assignment){
        String currDate = Instant.now().toString(); //Update to use Mocking
        if(subtractDate(currDate, assignment.getStartDate()) > 0){            
            return Double.NEGATIVE_INFINITY;
        } 
        else if ((subtractDate(currDate, assignment.getEndDate()) > 0) &&
            assignment.getLateDate() != null &&
            subtractDate(assignment.getLateDate(), currDate) >= 0) {
            return Double.POSITIVE_INFINITY;
        }
        else {
            int totalHrs = assignment.getEstimatedHours();
            int hrsStudied = assignment.getTotalHoursWorked();
            long daysToComplete = subtractDate(assignment.getStartDate(), assignment.getEndDate());
            if (daysToComplete == 0) {
                return Double.POSITIVE_INFINITY; // Same-day assignment, treat as highest priority
            }

            double daysElapsed = subtractDate(assignment.getStartDate(), currDate);
            double expectedHrsCompleted = (double) totalHrs * daysElapsed / daysToComplete;

            return (expectedHrsCompleted - hrsStudied);
        }
    }

    public double getPriorityPercent(Assignment a){
        Double priorityValue = getPriority(a);
        String currDate = Instant.now().toString(); //Update to use Mocking

        int totalHrs = a.getEstimatedHours();
        long daysToComplete = subtractDate(a.getStartDate(), a.getEndDate());
        if (daysToComplete == 0) {
            return Double.POSITIVE_INFINITY; // Same-day assignment, treat as highest priority
        }

        double daysElapsed = subtractDate(a.getStartDate(), currDate);
        double expectedHrsCompleted = (double) totalHrs * daysElapsed / daysToComplete;

        if(priorityValue.equals(Double.NEGATIVE_INFINITY)){
            return 0.0;
        }
        else if(priorityValue.equals(Double.POSITIVE_INFINITY)){
            return 100.0;
        }
        return (priorityValue / (totalHrs - expectedHrsCompleted));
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
