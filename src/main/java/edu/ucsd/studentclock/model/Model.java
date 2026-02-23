package edu.ucsd.studentclock.model;

import edu.ucsd.studentclock.repository.Repository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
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

    public boolean validateAssignmentDate(Assignment assignment) {
        Instant start = parseDate(assignment.getStartDate());
        Instant end = parseDate(assignment.getEndDate());

        return start.isBefore(end);
    }

    private Instant parseDate(String date) {
        if (!date.endsWith("Z")) date = date + "Z";
        return Instant.parse(date);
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

    public void addAssignment(Assignment assignment, Series series, Course course) {
        Integer seriesID = null;

        if (series != null) { 
            seriesID = series.getId();
        }

        assignment.setId(repo.addAssignment(assignment, seriesID, course.getId()));
        course.addAssignment(assignment);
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

    public int getWeeklyHours() {
        return repo.getWeeklyHours();
    }

    public void setWeeklyHours(int hours) {
        repo.setWeeklyHours(hours);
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


    public long subtractDate(String startDate, String endDate) {
        Instant start = parseDate(startDate);
        Instant end = parseDate(endDate);

        return ChronoUnit.DAYS.between(start, end);
    }

    public double getPriority(Assignment assignment){
        String currDate = Instant.now().toString();

        if (subtractDate(assignment.getStartDate(), currDate) < 0) {
            return Double.NEGATIVE_INFINITY;
        } else if ((subtractDate(currDate, assignment.getEndDate()) < 0) 
                    && assignment.getLateDate() != null 
                    && subtractDate(currDate, assignment.getLateDate()) >= 0) {
            return Double.POSITIVE_INFINITY;
        } else {
            long daysToComplete = subtractDate(assignment.getStartDate(), assignment.getEndDate());

            if (daysToComplete == 0) {
                return Double.POSITIVE_INFINITY;
            }

            int totalHrs = assignment.getEstimatedHours();
            double daysElapsed = subtractDate(assignment.getStartDate(), currDate) + 1;
            double expectedHrsCompleted = (double) totalHrs * daysElapsed / daysToComplete;
            double hrsStudied = (double) assignment.getTotalMinutesWorked() / 60;

            return expectedHrsCompleted - hrsStudied;
        }
    }

    public double getPriorityPercent(Assignment assignment) {
        long daysToComplete = subtractDate(assignment.getStartDate(), assignment.getEndDate());

        if (daysToComplete == 0) {
            return Double.POSITIVE_INFINITY;
        }

        Double priorityValue = getPriority(assignment);

        if (priorityValue.equals(Double.NEGATIVE_INFINITY)) {
            return 0.0;
        } else if (priorityValue.equals(Double.POSITIVE_INFINITY)) {
            return 100.0;
        }

        int totalHrs = assignment.getEstimatedHours();
        String currDate = Instant.now().toString(); // Update to use Mocking
        double daysElapsed = subtractDate(assignment.getStartDate(), currDate) + 1;
        double expectedHrsCompleted = (double) totalHrs * daysElapsed / daysToComplete;
        double hrsStudied = (double) assignment.getTotalMinutesWorked() / 60;

        System.out.println("Priority Value: " + priorityValue);
        System.out.println("Expected hours completed: " + expectedHrsCompleted + ", Hours studied: " + hrsStudied);
        
        double pp = (1 - hrsStudied / expectedHrsCompleted) * 100;
        System.out.println("Priority Percent: " + pp);

        return pp;
    }

    // Helper method to get assignments that will be shown on burn down chart
    private List<Assignment> getBDAssignments() {
        if (repo.getAssignments() != null) {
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
            if (validAssignments.size() > 0) {
                return validAssignments;
            }
        }
        return null;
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
            return LocalDateTime.ofInstant(parseDate(earliest.getStartDate()), ZoneId.of("Z"));
        }
        return null;
    }

    public LocalDateTime getBDEndDate() {
        Assignment latest = getBDLastAssignment();
        if (latest != null) {
            return LocalDateTime.ofInstant(parseDate(latest.getEndDate()), ZoneId.of("Z"));
        }
        return null;
    }

    public List<TimeEntry> getTimeEntries() {
        List<Assignment> validAssignments = getBDAssignments();
        if (validAssignments != null) {
            List<TimeEntry> timeEntries = new ArrayList<>();
            for (Assignment a : validAssignments) {
                List<TimeEntry> assignTE = repo.getTimeEntriesByAssignment(a.getId());
                if (assignTE != null) {
                    timeEntries.addAll(assignTE);
                }
            }
            return timeEntries;
        }
        return null;
    }

    public List<ChartPoint> getChartPoints() {
        List<ChartPoint> points = new ArrayList<>();
        List<Assignment> validAssignments = getBDAssignments(); 

        if (validAssignments != null) {
            List<TimeEntry> timeEntriesList = getTimeEntries();
            TimeEntry[] timeEntries = timeEntriesList.toArray(new TimeEntry[0]);
            Arrays.sort(timeEntries);
            double hrsCnt = getExpWorkHours();

            // Add top left point
            points.add(new ChartPoint(getBDStartDate().with(LocalTime.MIN), hrsCnt, 0, true));

            if (timeEntries != null) {
                // Set up daily increments (Each x axis point has 00:00:00 hr:min:sec)
                Instant curEndTime = parseDate(timeEntries[0].getEndTime());
                LocalDateTime curEnd = LocalDateTime.ofInstant(curEndTime, ZoneId.of("Z"));
                LocalDateTime curStart = curEnd.with(LocalTime.MIN); // Assuming clockin/clockout takes < 1 day
                curEnd = curEnd.plusDays(1).with(LocalTime.MIN); // Take the ceiling for end days (or floor of the next day)
                List<TimeEntry> curEntries = new ArrayList<>();
                double startHrsCnt = hrsCnt;

                for (TimeEntry t : timeEntries) {
                    LocalDateTime endTime = LocalDateTime.ofInstant(parseDate(t.getEndTime()), ZoneId.of("Z"));
                    LocalDateTime startTime = LocalDateTime.ofInstant(parseDate(t.getStartTime()), ZoneId.of("Z"));
                    if (endTime.compareTo(curEnd) < 0) {
                        curEntries.add(t);
                    }
                    else {
                        if (curEntries.size() > 0) {
                            // Add starting points
                            for (TimeEntry te : curEntries) {
                                points.add(new ChartPoint(curStart, startHrsCnt, te.getAssignment().getCourse().getId(), true));
                            }
                            // Add ending points
                            for (TimeEntry te : curEntries) {
                                points.add(new ChartPoint(curEnd, hrsCnt, te.getAssignment().getCourse().getId(), false));
                            }
                            curEnd = endTime.plusDays(1).with(LocalTime.MIN);
                            curStart = endTime.with(LocalTime.MIN);
                            curEntries.clear();
                            curEntries.add(t);
                            startHrsCnt = hrsCnt;
                        }
                    }       
                    hrsCnt = Math.max(0.0, hrsCnt - (t.getDurationMins() / 60.0));             
                }
                if (curEntries.size() > 0) {
                    // Add starting points
                    for (TimeEntry te : curEntries) {
                        points.add(new ChartPoint(curStart, startHrsCnt, te.getAssignment().getCourse().getId(), true));
                    }
                    // Add ending points
                    for (TimeEntry te : curEntries) {
                        points.add(new ChartPoint(curEnd, hrsCnt, te.getAssignment().getCourse().getId(), false));
                    }
                }
                // Add point for current day
                if (LocalDateTime.now().isAfter(curEnd)) {
                    LocalDateTime nowFloor = LocalDateTime.now().with(LocalTime.MIN);
                    points.add(new ChartPoint(nowFloor, hrsCnt, 0, false));
                }
            }
            else {
                // Add point for current day
                points.add(new ChartPoint(LocalDateTime.now().with(LocalTime.MIN), hrsCnt, 0, false));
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
            // Assume -1 course id for straight line
            points.add(new ChartPoint(startDate, expHours, -1, true)); 
            points.add(new ChartPoint(endDate, 0, -1, false));  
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