package edu.ucsd.studentclock.model;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

import edu.ucsd.studentclock.repository.Repository;

/**
 * Coordinates repository access and domain services for the application.
 */
public class Model {
    private Repository repo;
    private ITimeService timeService;
    private IPriorityService priorityService;
    private IChartService chartService;
    private IStatsService statsService;

    /**
     * Creates a model with the default service implementations.
     *
     * @param repo the backing repository
     */
    public Model(Repository repo) {
        this.repo = repo;
        this.timeService = new TimeService();
        this.priorityService = new PriorityService(repo, timeService);
        this.chartService = new ChartService(repo, timeService, priorityService);
        this.statsService = new StatsService(repo, timeService);
    }

    /**
     * Creates a model with injected services, primarily for testing.
     *
     * @param repo the backing repository
     * @param timeService the time service
     * @param priorityService the priority service
     * @param chartService the chart service
     * @param statsService the statistics service
     */
    public Model(Repository repo, ITimeService timeService, IPriorityService priorityService,
                 IChartService chartService, IStatsService statsService) {
        this.repo = repo;
        this.timeService = timeService;
        this.priorityService = priorityService;
        this.chartService = chartService;
        this.statsService = statsService;
    }

    public void setClock(Clock clock) {
        timeService.setClock(clock);
    }

    public String getTime() {
        return timeService.getTime();
    }

    /**
     * Adds a course and assigns it the generated repository id on success.
     *
     * @param course the course to add
     * @return true if the course was stored successfully
     */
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

    /**
     * Adds an assignment only if its date range is valid, then updates the
     * in-memory course with the persisted assignment id.
     *
     * @param assignment the assignment to add
     * @param seriesId the optional parent series id
     * @param courseId the owning course id
     * @return true if the assignment was stored successfully
     */
    public boolean addAssignment(Assignment assignment, Integer seriesId, int courseId) {
        if (!validateAssignmentDate(assignment)) return false;
        int newId = repo.addAssignment(assignment, seriesId, courseId);
        if (newId == -1) return false;
        assignment.setId(newId);
        assignment.getCourse().addAssignment(assignment);
        return true;
    }

    /**
     * Checks that an assignment does not end before it starts.
     *
     * @param assignment the assignment to validate
     * @return true when the assignment date range is valid
     */
    public boolean validateAssignmentDate(Assignment assignment) {
        return DateUtils.daysBetween(assignment.getStartDate(), assignment.getEndDate()) >= 0;
    }

    public List<Assignment> getAssignments() {
        return repo.getAssignments();
    }

    public void setAssignmentDoneStatus(Assignment assignment, boolean isDone) {
        assignment.setDoneStatus(isDone);
        repo.updateAssignmentDoneStatus(assignment.getId(), isDone);
    }

    /**
     * Adds a series under the given course and assigns its generated id.
     *
     * @param series the series to add
     * @param course the owning course
     * @return true if the series was stored successfully
     */
    public boolean addSeries(Series series, Course course) {
        int newId = repo.addSeries(series, course.getId());
        if (newId == -1) return false;
        series.setId(newId);
        return true;
    }

    /**
     * Adds a series under the given course id and assigns its generated id.
     *
     * @param series the series to add
     * @param courseId the owning course id
     * @return true if the series was stored successfully
     */
    public boolean addSeries(Series series, int courseId) {
        int newId = repo.addSeries(series, courseId);
        if (newId == -1) return false;
        series.setId(newId);
        return true;
    }

    public List<Series> getSeries() {
        return repo.getSeries();
    }

    public int getWeeklyHours() {
        return repo.getWeeklyHours();
    }

    public void setWeeklyHours(int hours) {
        repo.setWeeklyHours(hours);
    }

    /**
     * Records a time entry and updates the assignment's accumulated minutes.
     *
     * @param entry the time entry to add
     */
    public void addTimeEntry(TimeEntry entry) {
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

    public double getPriority(Assignment assignment) {
        return priorityService.getPriority(assignment);
    }

    public double getPriorityPercent(Assignment assignment) {
        return priorityService.getPriorityPercent(assignment);
    }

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

    public void clearData() {
        repo.clearData();
    }

    /**
     * Returns a clamped behind-schedule percentage in the range [0, 100].
     *
     * @param assignment the assignment to evaluate
     * @return the clamped percentage value
     */
    public int behindSchedule(Assignment assignment) {
        double percent = priorityService.getPriorityPercent(assignment);
        return (int) Math.max(0, Math.min(100, percent));
    }
}
