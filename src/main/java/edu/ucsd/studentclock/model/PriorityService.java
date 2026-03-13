package edu.ucsd.studentclock.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import edu.ucsd.studentclock.repository.Repository;

/**
 * Computes assignment priority values based on schedule, expected progress,
 * and recorded work time.
 */
public class PriorityService implements IPriorityService {
    private Repository repo;
    private ITimeService timeService;

    /**
     * Creates a priority service backed by the repository and time service.
     *
     * @param repo the repository used to read assignments and settings
     * @param timeService the time service used to determine the current date
     */
    public PriorityService(Repository repo, ITimeService timeService) {
        this.repo = repo;
        this.timeService = timeService;
    }

    /**
     * Returns a percentage indicating how far behind schedule an assignment is.
     *
     * @param assignment the assignment to evaluate
     * @return the priority percentage
     */
    public double getPriorityPercent(Assignment assignment) {
        long daysToComplete = DateUtils.daysBetween(assignment.getStartDate(), assignment.getEndDate());

        double min = 0.0;
        double max = 100.0;

        if (daysToComplete == 0) {
            return 100.0;
        }

        Double priorityValue = getPriority(assignment);

        if (priorityValue.equals(Double.NEGATIVE_INFINITY)) {
            return min;
        } else if (priorityValue.equals(Double.POSITIVE_INFINITY)) {
            return max;
        }

        double expectedHrsCompleted = calculateExpectedHours(assignment);

        if (expectedHrsCompleted > assignment.getEstimatedHours()) {
            expectedHrsCompleted = assignment.getEstimatedHours();
        }

        double hrsStudied = assignment.getTotalMinutesWorked() / 60.0;
        return (1 - hrsStudied / expectedHrsCompleted) * 100;
    }

    /**
     * Returns the current priority value for an assignment.
     *
     * @param assignment the assignment to evaluate
     * @return the priority value, or an infinity sentinel for edge cases
     */
    public double getPriority(Assignment assignment) {
        String currDate = timeService.getTime();

        if (DateUtils.daysBetween(assignment.getStartDate(), assignment.getEndDate()) == 0) {
            return Double.POSITIVE_INFINITY;
        }

        if (DateUtils.daysBetween(assignment.getStartDate(), currDate) < 0) {
            return Double.NEGATIVE_INFINITY;
        } else if ((DateUtils.daysBetween(currDate, assignment.getEndDate()) <= 0)
                && assignment.getLateDate() != null
                && DateUtils.daysBetween(currDate, assignment.getLateDate()) >= 0) {
            return Double.POSITIVE_INFINITY;
        } else {
            double expectedHrsCompleted = calculateExpectedHours(assignment);

            if (expectedHrsCompleted > assignment.getEstimatedHours()) {
                expectedHrsCompleted = assignment.getEstimatedHours();
            }

            double hrsStudied = assignment.getTotalMinutesWorked() / 60.0;
            return expectedHrsCompleted - hrsStudied;
        }
    }

    private double calculateExpectedHours(Assignment assignment) {
        long daysToComplete = DateUtils.daysBetween(assignment.getStartDate(), assignment.getEndDate());

        String currDate = timeService.getTime();

        double daysElapsed = DateUtils.daysBetween(assignment.getStartDate(), currDate) + 1;
        int weeklyHours = repo.getWeeklyHours();
        double totalDailyHrsNeeded = getTotalDailyHrsNeeded();
        double expectedHrsCompleted;

        if (weeklyHours > 0 && totalDailyHrsNeeded > 0) {
            double assignmentWeight = (double) assignment.getEstimatedHours() / (totalDailyHrsNeeded * daysToComplete);
            double dailyHrs = weeklyHours / 7.0;
            if (dailyHrs < totalDailyHrsNeeded) {
                dailyHrs = totalDailyHrsNeeded;
            }

            double assignmentDailyExpectedHrs = assignmentWeight * dailyHrs;
            expectedHrsCompleted = assignmentDailyExpectedHrs * daysElapsed;
        } else {
            expectedHrsCompleted = (double) assignment.getEstimatedHours() * daysElapsed / daysToComplete;
        }

        return expectedHrsCompleted;
    }

    private double getTotalDailyHrsNeeded() {
        List<Assignment> validAssignments = getBDAssignments();

        if (validAssignments == null || validAssignments.isEmpty()) {
            return 0.0;
        }

        double totalDailyHrsNeeded = 0;

        for (Assignment assignment : validAssignments) {
            long daysToComplete = DateUtils.daysBetween(assignment.getStartDate(), assignment.getEndDate());

            if (daysToComplete > 0) {
                totalDailyHrsNeeded += (double) assignment.getEstimatedHours() / daysToComplete;
            } else {
                totalDailyHrsNeeded += assignment.getEstimatedHours();
            }
        }

        return totalDailyHrsNeeded;
    }

    /**
     * Returns assignments currently active in the burndown window.
     *
     * @return the active assignments, or null if none qualify
     */
    public List<Assignment> getBDAssignments() {
        if (repo.getAssignments() != null) {
            List<Assignment> validAssignments = new ArrayList<>();
            Instant currentLocalTime = DateUtils.parseDate(timeService.getTime());

            for (Assignment a : repo.getAssignments()) {
                Instant start = DateUtils.parseDate(a.getStartDate());
                if (!start.isBefore(currentLocalTime)) {
                    continue;
                }

                Instant end = DateUtils.parseDate(a.getEndDate());
                if (!end.isAfter(currentLocalTime)) {
                    continue;
                }

                validAssignments.add(a);
            }

            if (!validAssignments.isEmpty()) {
                return validAssignments;
            }
        }

        return null;
    }
}
