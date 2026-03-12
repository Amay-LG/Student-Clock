package edu.ucsd.studentclock.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import edu.ucsd.studentclock.repository.Repository;

public class PriorityService implements IPriorityService{
    private Repository repo;
    private ITimeService timeService;

    public PriorityService (Repository repo, ITimeService timeService) {
        this.repo = repo;
        this.timeService = timeService;
    }

    public double getPriorityPercent(Assignment assignment) {
        long daysToComplete = DateUtils.daysBetween(assignment.getStartDate(), assignment.getEndDate());

        double min = 0.0;
        double max = 100.0;

        if (daysToComplete == 0) {
            return 100.0;
            // return Double.POSITIVE_INFINITY;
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

        double hrsStudied = (double) assignment.getTotalMinutesWorked() / 60;

        System.out.println("Priority Value: " + priorityValue);
        System.out.println("Expected hours completed: " + expectedHrsCompleted + ", Hours studied: " + hrsStudied);
        
        double pp = (1 - hrsStudied / expectedHrsCompleted) * 100;
        System.out.println("Priority Percent: " + pp);

        return pp;
    }

    public double getPriority(Assignment assignment){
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
        } 
        else {
            double expectedHrsCompleted = calculateExpectedHours(assignment);

            if (expectedHrsCompleted > assignment.getEstimatedHours()) {
                expectedHrsCompleted = assignment.getEstimatedHours();
            }
            
            double hrsStudied = (double) assignment.getTotalMinutesWorked() / 60;

            return expectedHrsCompleted - hrsStudied;
        }
    }

    private double calculateExpectedHours(Assignment assignment){
        long daysToComplete = DateUtils.daysBetween(assignment.getStartDate(), assignment.getEndDate());

        String currDate = timeService.getTime();

        double daysElapsed = DateUtils.daysBetween(assignment.getStartDate(), currDate) + 1;
        int weeklyHours = repo.getWeeklyHours();
        double totalDailyHrsNeeded = getTotalDailyHrsNeeded();
        double expectedHrsCompleted;

        if (weeklyHours > 0 && totalDailyHrsNeeded > 0) {
            double assignmentWeight = (double) assignment.getEstimatedHours() / (totalDailyHrsNeeded * daysToComplete);
            System.out.println("Assignment weight: " + assignmentWeight);
            double dailyHrs = weeklyHours / 7.0;
            System.out.println("Daily hours (old): " + dailyHrs);
            if (dailyHrs < totalDailyHrsNeeded) {
                dailyHrs = totalDailyHrsNeeded;
            }

            System.out.println("Daily hours (new): " + dailyHrs);
            double assignmentDailyExpectedHrs = assignmentWeight * dailyHrs;
            System.out.println("Hours that need to be completed daily for this assignment: " + assignmentDailyExpectedHrs);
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

    public List<Assignment> getBDAssignments() {
        if (repo.getAssignments() != null) {
            List<Assignment> validAssignments = new ArrayList<>();
            Instant currentLocalTime = DateUtils.parseDate(timeService.getTime());

            for (Assignment a : repo.getAssignments()) {
                Instant start = DateUtils.parseDate(a.getStartDate());
                if (!start.isBefore(currentLocalTime)) {
                    continue;
                }
                // Not accounting for late days yet
                Instant end = DateUtils.parseDate(a.getEndDate()); 
                if (!end.isAfter(currentLocalTime)) {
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
}
