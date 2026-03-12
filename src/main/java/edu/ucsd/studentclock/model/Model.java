package edu.ucsd.studentclock.model;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

import edu.ucsd.studentclock.repository.Repository;

public class Model {
    private Repository repo;
    private TimeService timeService;
    private PriorityService priorityService;
    private ChartService chartService;
    private StatsService statsService;


    // default constructor with hardcoded instances of services
    public Model(Repository repo) {
        this.repo = repo;
        this.timeService = new TimeService();
        this.priorityService = new PriorityService(repo, timeService);
        this.chartService = new ChartService(repo, timeService, priorityService);
        this.statsService = new StatsService(repo, timeService);
    }

    // constructing for testing with injected services
    public Model(Repository repo, TimeService timeService, PriorityService priorityService,
                 ChartService chartService, StatsService statsService) {
        this.repo = repo;
        this.timeService = timeService;
        this.priorityService = priorityService;
        this.chartService = chartService;
        this.statsService = statsService;
    }

    // time methods

    public void setClock(Clock clock) {
        timeService.setClock(clock);
    }

    public String getTime() {
        return timeService.getTime();
    }

    // course methods

    public boolean addCourse(Course course) {
        int newId = repo.addCourse(course);
        if (newId == -1) return false;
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

    // assignment methods

    public boolean addAssignment(Assignment assignment, Integer seriesId, int courseId) {
        if (!validateAssignmentDate(assignment)) return false;
        int newId = repo.addAssignment(assignment, seriesId, courseId);
        if (newId == -1) return false;
        assignment.setId(newId);
        return true;
    }

    public void addAssignment(Assignment assignment, Series series, Course course) {
        Integer seriesID = (series != null) ? series.getId() : null;
        assignment.setId(repo.addAssignment(assignment, seriesID, course.getId()));
        course.addAssignment(assignment);
    }

    public boolean validateAssignmentDate(Assignment assignment) {
        return DateUtils.daysBetween(assignment.getStartDate(), assignment.getEndDate()) > 0;
    }

    public Assignment getAssignmentById(int assignId) {
        return repo.getAssignmentById(assignId);
    }

    public List<Assignment> getAssignments() {
        return repo.getAssignments();
    }

    public void setAssignmentDoneStatus(Assignment assignment, boolean isDone) {
        assignment.setDoneStatus(isDone);
        repo.updateAssignmentDoneStatus(assignment.getId(), isDone);
    }

    public void deleteAssignment(Assignment assignment) {
        repo.deleteAssignment(assignment.getId());
    }

    public int behindSchedule(Assignment assignment) {
        return 0;
    }

    // series methods

    public boolean addSeries(Series series, Course course) {
        int newId = repo.addSeries(series, course.getId());
        if (newId == -1) return false;
        series.setId(newId);
        return true;
    }

    public boolean addSeries(Series series, int courseId) {
        int newId = repo.addSeries(series, courseId);
        if (newId == -1) return false;
        series.setId(newId);
        return true;
    }

    public List<Series> getSeries() {
        return repo.getSeries();
    }

    public void deleteSeries(Series series) {
        repo.deleteSeries(series.getId());
    }

    // weekly hours methods

    public int getWeeklyHours() {
        return repo.getWeeklyHours();
    }

    public void setWeeklyHours(int hours) {
        repo.setWeeklyHours(hours);
    }

    // time entry methods

    public void addTimeEntry(TimeEntry entry) {
        System.out.print("Adding entry: " + entry.getDurationMins() + " for assignment, " + entry.getAssignment().getName());
        System.out.println("Start time: " + entry.getStartTime());
        repo.addTimeEntry(entry);
        entry.getAssignment().addMinutes(entry.getDurationMins());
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


    public int studyHrsRemaining() {
        return statsService.studyHrsRemaining();
    }

    // priority methods

    public double getPriority(Assignment assignment) {
        return priorityService.getPriority(assignment);
    }

    public double getPriorityPercent(Assignment assignment) {
        return priorityService.getPriorityPercent(assignment);
    }

    // chart methods

    public List<ChartPoint> getChartPoints() {
        return chartService.getChartPoints();
    }

    public List<ChartPoint> getExpChartPoints() {
        return chartService.getExpChartPoints();
    }

    public LocalDateTime getBDStartDate() {
        return chartService.getBDStartDate();
    }

    public LocalDateTime getBDEndDate() {
        return chartService.getBDEndDate();
    }

    public List<TimeEntry> getTimeEntries() {
        return chartService.getTimeEntries();
    }

    public int getExpWorkHours() {
        return chartService.getExpWorkHours();
    }

    public long subtractDate(String startDate, String endDate) {
        return DateUtils.daysBetween(startDate, endDate);
    }

    // data methods

    public void clearData() {
        repo.clearData();
    }
}
