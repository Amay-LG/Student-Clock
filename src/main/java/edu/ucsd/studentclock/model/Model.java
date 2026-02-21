package edu.ucsd.studentclock.model;

import edu.ucsd.studentclock.repository.Repository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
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
        String currDate = Instant.now().toString();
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

    // Helper method to get assignments that will be shown on burn down chart
    private List<Assignment> getBDAssignments() {
        List<Assignment> validAssignments = new ArrayList<>();

        for (Assignment a : repo.getAssignments()) {
            Instant start = parseDate(a.getStartDate());
            if (!start.isBefore(Instant.now())) {
                continue;
            }
            // Not accounting for late days yet
            Instant end = parseDate(a.getEndDate()); 
            if (!end.isAfter(Instant.now())) {
                continue;
            }
            validAssignments.add(a);
        }
        return validAssignments;
    }

    public int getExpWorkHours() {
        List<Assignment> validAssignments = getBDAssignments();
        if (validAssignments != null) {
            // Get total expected work hours for all valid assignments
            int totalHours = 0;
            for (Assignment a : validAssignments) {
                totalHours += a.getEstimatedHours();
            }
            return totalHours;
        }
        return 0;
    }

    private Assignment getBDEarliestAssignment() {
        List<Assignment> validAssignments = getBDAssignments();

        if (validAssignments != null) {
            Assignment earliest = validAssignments.get(0);

            for (Assignment a : validAssignments) {
                Instant newStart = parseDate(a.getStartDate());
                if (newStart.isBefore(parseDate(earliest.getStartDate()))) {
                    earliest = a;
                }
            }
            return earliest;
        }
        return null;
    }

    private Assignment getBDLastAssignment() {
        List<Assignment> validAssignments = getBDAssignments();

        if (validAssignments != null) {
            // Instant latest = parseDate(validAssignments.get(0).getEndDate());
            Assignment latest = validAssignments.get(0);

            for (Assignment a : validAssignments) {
                Instant newEnd = parseDate(a.getEndDate());
                if (newEnd.isAfter(parseDate(latest.getEndDate()))) {
                    latest = a;
                }
            }
            return latest;
        }
        return null;
    }

    public LocalDateTime getBDStartDate() {
        Assignment earliest = getBDEarliestAssignment();
        if (earliest != null) {
            return LocalDateTime.ofInstant(parseDate(earliest.getStartDate()), ZoneId.systemDefault());
        }
        return null;
    }

    public LocalDateTime getBDEndDate() {
        Assignment latest = getBDLastAssignment();
        if (latest != null) {
            return LocalDateTime.ofInstant(parseDate(latest.getEndDate()), ZoneId.systemDefault());
        }
        return null;
    }

    private List<TimeEntry> getTimeEntries() {
        List<Assignment> validAssignments = getBDAssignments();
        if (validAssignments != null) {
            List<TimeEntry> timeEntries = new ArrayList<>();
            for (Assignment a : validAssignments) {
                timeEntries.addAll(repo.getTimeEntriesByAssignment(a.getId()));
            }
            return timeEntries;
        }
        return null;
    }

    public List<ChartPoint> getChartPoints() {
        List<ChartPoint> points = new ArrayList<>();
        List<TimeEntry> timeEntriesList = getTimeEntries();
        if (timeEntriesList != null) {
            TimeEntry[] timeEntries = (TimeEntry[])this.getTimeEntries().toArray();
            Arrays.sort(timeEntries);
            double hrsCnt = getExpWorkHours();

            // Add top left point
            points.add(new ChartPoint(getBDStartDate(), hrsCnt, -1));

            if (timeEntries != null) {
                for (TimeEntry t : timeEntries) {
                    LocalDateTime endTime = LocalDateTime.ofInstant(parseDate(t.getEndTime()), ZoneId.systemDefault());
                    hrsCnt -= (t.getDurationMins() / 60.0);
                    points.add(new ChartPoint(endTime, hrsCnt, t.getAssignment().getCourse().getId()));
                }
            }
            else {
                // Add point for current day
                points.add(new ChartPoint(LocalDateTime.now(), hrsCnt, -1));
            }

            return points;
        }
        return null;
    }

    public List<ChartPoint> getExpChartPoints() {
        List<ChartPoint> points = new ArrayList<>();
        LocalDateTime startDate = getBDStartDate();
        LocalDateTime endDate = getBDEndDate();
        double expHours = getExpWorkHours();
        if (startDate != null && endDate != null) {
            points.add(new ChartPoint(startDate, expHours, -1)); // Assume -1 course id for straight line
            points.add(new ChartPoint(endDate, 0, -1));    // Straight line doesn't correspond with a course
            return points;
        }
        return null;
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
