package edu.ucsd.studentclock.model;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import edu.ucsd.studentclock.repository.Repository;

public class ChartService implements IChartService {
    private Repository repo;
    private ITimeService timeService;
    private IPriorityService priorityService;
    public ChartService(Repository repo, ITimeService timeService, IPriorityService priorityService){
        this.repo = repo;
        this.timeService = timeService;
        this.priorityService = priorityService;
    }
    public List<ChartPoint> getChartPoints() {
        List<ChartPoint> points = new ArrayList<>();
        List<Assignment> validAssignments = priorityService.getBDAssignments();

        if (validAssignments != null) {
            List<TimeEntry> timeEntriesList = getTimeEntries();
            System.out.println("DEBUG Model.getChartPoints: Found " + timeEntriesList.size() + " time entries in the big picture timeframe");

            TimeEntry[] timeEntries = timeEntriesList.toArray(new TimeEntry[0]);
            Arrays.sort(timeEntries);
            double hrsCnt = getExpWorkHours();

            // Add top left point
            points.add(new ChartPoint(getBDStartDate().with(LocalTime.MIN), hrsCnt, 0, true));

            System.out.println("DEBUG Model.getChartPoints: Set big picture start date to " + getBDStartDate().with(LocalTime.MIN));

            if (timeEntries != null && timeEntries.length > 0) {
                // Set up daily increments (Each x axis point has 00:00:00 hr:min:sec)
                if (timeEntries[0].getEndTime() == null || timeEntries[0].getEndTime().equals("Tnull:null:00Z")) {
                    System.out.println("DEBUG Model.getChartPoints: Could not get end time for first time entry");
                    return null;
                }
                Instant curEndTime;
                if (timeEntries[0].getEndTime() == null) {
                    curEndTime = getBDStartDate().with(LocalTime.MIN).toInstant(ZoneOffset.of("Z"));
                }
                else {
                    curEndTime = DateUtils.parseDate(timeEntries[0].getEndTime());
                }
                LocalDateTime curEnd = LocalDateTime.ofInstant(curEndTime, ZoneId.of("Z"));
                LocalDateTime curStart = curEnd.with(LocalTime.MIN); // Assuming clockin/clockout takes < 1 day
                curEnd = curEnd.plusDays(1).with(LocalTime.MIN); // Take the ceiling for end days (or floor of the next day)
                List<TimeEntry> curEntries = new ArrayList<>();
                double startHrsCnt = hrsCnt;

                for (TimeEntry t : timeEntries) {
                    LocalDateTime endTime = LocalDateTime.ofInstant(DateUtils.parseDate(t.getEndTime()), ZoneId.of("Z"));
                    LocalDateTime startTime = LocalDateTime.ofInstant(DateUtils.parseDate(t.getStartTime()), ZoneId.of("Z"));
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
                String curTime = timeService.getTime();
                LocalDateTime curDateTime = LocalDateTime.ofInstant(DateUtils.parseDate(curTime), ZoneId.of("Z"));
                if (curDateTime.isAfter(curEnd)) {
                    LocalDateTime nowFloor = curDateTime.with(LocalTime.MIN);
                    points.add(new ChartPoint(nowFloor, hrsCnt, 0, false));
                }
            }
            else {
                // Add point for current day
                String curTime = timeService.getTime();
                LocalDateTime curDateTime = LocalDateTime.ofInstant(DateUtils.parseDate(curTime), ZoneId.of("Z"));
                points.add(new ChartPoint(curDateTime.with(LocalTime.MIN), hrsCnt, 0, false));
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
            // Floor to midnight for consistency with actual points
            // Assume -1 course id for straight line
            points.add(new ChartPoint(startDate.with(LocalTime.MIN), expHours, -1, true));
            points.add(new ChartPoint(endDate.with(LocalTime.MIN), 0, -1, false));
            return points;
        }
        return null;
    }

    public int getExpWorkHours() {
        List<Assignment> validAssignments = priorityService.getBDAssignments();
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

    public LocalDateTime getBDStartDate() {
        Assignment earliest = getBDEarliestAssignment();
        if (earliest != null) {
            return LocalDateTime.ofInstant(DateUtils.parseDate(earliest.getStartDate()), ZoneId.of("Z"));
        }
        return null;
    }

    public LocalDateTime getBDEndDate() {
        Assignment latest = getBDLastAssignment();
        if (latest != null) {
            return LocalDateTime.ofInstant(DateUtils.parseDate(latest.getEndDate()), ZoneId.of("Z"));
        }
        return null;
    }

    private Assignment getBDEarliestAssignment() {
        List<Assignment> validAssignments = priorityService.getBDAssignments();
        if (validAssignments != null) {
            Assignment earliest = validAssignments.get(0);

            for (Assignment a : validAssignments) {
                Instant newStart = DateUtils.parseDate(a.getStartDate());
                if (newStart.isBefore(DateUtils.parseDate(earliest.getStartDate()))) {
                    earliest = a;
                }
            }
            return earliest;
        }
        return null;
    }

    private Assignment getBDLastAssignment() {
        List<Assignment> validAssignments = priorityService.getBDAssignments();
        if (validAssignments != null) {
            // Instant latest = parseDate(validAssignments.get(0).getEndDate());
            Assignment latest = validAssignments.get(0);

            for (Assignment a : validAssignments) {
                Instant newEnd = DateUtils.parseDate(a.getEndDate());
                if (newEnd.isAfter(DateUtils.parseDate(latest.getEndDate()))) {
                    latest = a;
                }
            }
            return latest;
        }
        return null;
    }

    public List<TimeEntry> getTimeEntries() {
        List<Assignment> validAssignments = priorityService.getBDAssignments();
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
}
