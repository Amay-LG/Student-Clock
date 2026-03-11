package edu.ucsd.studentclock.model;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import edu.ucsd.studentclock.presenter.ObserverSubjectInterfaces.Observer;
import edu.ucsd.studentclock.repository.Repository;
import edu.ucsd.studentclock.view.PriorityView;

public class Model {
    private Repository repo;
    private String mockTime = null;

    
    private List<Observer> observers = new ArrayList<>();

    public void addObserver(Observer observer) {
        observers.add(observer);
    }

    private void notifyObservers() {
        for (Observer o : observers) {
            o.update();
        }
    }
    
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

    public void setMockTime(String mockTime){
        this.mockTime = mockTime;
    }

    public void setCurrTime(){
        mockTime = null;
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

    /**
     * Calculates the remaining study hours for the current week.
     * Returns weekly hours minus hours already logged this week.
     */
    /**
     * Calculates study minutes remaining for the current week (Monday-Sunday in PST).
     * @return Weekly minutes commitment minus minutes logged this week (minimum 0)
     */
    public int studyHrsRemaining() {
        // Get the weekly commitment in minutes
        int weeklyHours = repo.getWeeklyHours();
        int weeklyMinutes = weeklyHours * 60;

        // Get all time entries
        List<TimeEntry> allEntries = repo.getTotalTimeEntries();

        if (allEntries == null || allEntries.isEmpty()) {
            return weeklyMinutes;
        }

        // Calculate start of current week (Monday at 00:00 PST)
        ZoneId pstZone = ZoneId.of("America/Los_Angeles");
        // Use mock time if set, otherwise use current time
        Instant currentTime = parseDate(getTime());
        LocalDateTime now = LocalDateTime.ofInstant(currentTime, pstZone);

        // Calculate Monday of the current week
        // If today is Sunday, go back to previous Monday (6 days ago)
        // Otherwise, go back to the most recent Monday
        int dayOfWeek = now.getDayOfWeek().getValue(); // Monday=1, Sunday=7
        int daysToSubtract = (dayOfWeek == 7) ? 6 : (dayOfWeek - 1);
        LocalDateTime startOfWeek = now.minusDays(daysToSubtract).with(LocalTime.MIN);
        Instant weekStart = startOfWeek.atZone(pstZone).toInstant();

        // Sum minutes logged this week
        int minutesLoggedThisWeek = 0;
        for (TimeEntry entry : allEntries) {
            // Skip entries with null start times (defensive programming)
            if (entry.getStartTime() == null) {
                continue;
            }

            Instant entryTime = parseDate(entry.getStartTime());
            if (entryTime.isAfter(weekStart) || entryTime.equals(weekStart)) {
                minutesLoggedThisWeek += (int) entry.getDurationMins();
            }
        }

        // Calculate remaining minutes
        int remaining = weeklyMinutes - minutesLoggedThisWeek;

        // Don't allow negative - show 0 if over commitment
        return Math.max(0, remaining);
    }

    //TODO:
    public int behindSchedule(Assignment assignment) {
        return 0;
    }

    public String getStudyStatus(){
        List<Course> courses = this.getCourses();

        double sumOfPercents = 0;
        double totalAssignments = 0;
        int status = 0;
        String studyStatus = "On track";
        double value = 0;

        if (courses != null) {
            for (Course c : courses) {
                List<Assignment> assignments = c.getAssignments();
                if (assignments != null) {
                    for(Assignment a: assignments){
                        long daysToComplete = this.subtractDate(a.getStartDate(), a.getEndDate());
                        double totalDailyHrsNeeded = this.getTotalDailyHrsNeeded();
                        double assignmentWeight = 0;
                        assignmentWeight = (double) a.getEstimatedHours() / (totalDailyHrsNeeded * daysToComplete);
                        sumOfPercents += this.getPriorityPercent(a)*assignmentWeight;
                        System.out.println(sumOfPercents);
                        totalAssignments += 1;
                    }
                }
            }
            if(totalAssignments != 0){
                status = (int) Math.round(sumOfPercents);
            }
            if(sumOfPercents==Double.POSITIVE_INFINITY){
                status = 100;
            }
            if(sumOfPercents==Double.NEGATIVE_INFINITY){
                status = -100;
            }
        }
        
        if(status == 0){
            studyStatus = "On track";
        }
        else if(status < 0){
            studyStatus = -status + "% ahead";
        }
        else{
            studyStatus = status + "% behind";
        }
        return studyStatus;
    }

    public void clearData() {
        repo.clearData();
    }

    public void addTimeEntry(TimeEntry entry) {
        System.out.print("Adding entry: " + entry.getDurationMins() + " for assignment, " + entry.getAssignment().getName());
        System.out.println("Start time: " + entry.getStartTime());
        repo.addTimeEntry(entry);
        Assignment assignment = entry.getAssignment();
        assignment.addMinutes(entry.getDurationMins());
        notifyObservers();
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

    public String getTime() {
        return (mockTime == null) ? (LocalDateTime.now().toInstant(ZoneOffset.UTC).toString()) : mockTime;
    }   

    public boolean isUsingMockTime() {
        return mockTime != null;
    }

    public static String formatTime(String isoInstant) {
        try {
            Instant instant = Instant.parse(isoInstant);
            LocalDateTime dt = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
            java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("MMMM d, yyyy HH:mm");
            return dt.format(fmt);
        } catch (Exception e) {
            // in case someone passes an unexpected string
            return isoInstant;
        }
    }

    public static String formatTime(String isoInstant, boolean isMock) {
        try {
            Instant instant = Instant.parse(isoInstant);
            LocalDateTime dt;
            if (isMock) {
                dt = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
            } else {
                dt = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
            }
            java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("MMMM d, yyyy HH:mm");
            return dt.format(fmt);
        } catch (Exception e) {
            return isoInstant;
        }
    }

    public double getPriority(Assignment assignment) {
        String currDate = getTime();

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

            double daysElapsed = subtractDate(assignment.getStartDate(), currDate) + 1;
            int weeklyHours = getWeeklyHours();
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

            if (expectedHrsCompleted > assignment.getEstimatedHours()) {
                expectedHrsCompleted = assignment.getEstimatedHours();
            }
            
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

        String currDate = getTime();
        double daysElapsed = subtractDate(assignment.getStartDate(), currDate) + 1;
        int weeklyHours = getWeeklyHours();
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

    public double getTotalDailyHrsNeeded() {
        List<Assignment> validAssignments = getBDAssignments();
        //System.out.println(validAssignments.size());

        if (validAssignments == null || validAssignments.isEmpty()) {
            return 0.0;
        }

        double totalDailyHrsNeeded = 0;

        for (Assignment assignment : validAssignments) {
            long daysToComplete = subtractDate(assignment.getStartDate(), assignment.getEndDate());

            if (daysToComplete > 0) {
                totalDailyHrsNeeded += (double) assignment.getEstimatedHours() / daysToComplete;
            } else {
                totalDailyHrsNeeded += assignment.getEstimatedHours(); 
            }
        }

        return totalDailyHrsNeeded;
    }

    // Helper method to get assignments that will be shown on burn down chart
    private List<Assignment> getBDAssignments() {
        //TODO
        System.out.println("repo size " + repo.getAssignments().size());
        if (repo.getAssignments() != null) {
            List<Assignment> validAssignments = new ArrayList<>();
            Instant currentLocalTime = parseDate(getTime());

            for (Assignment a : repo.getAssignments()) {
                Instant start = parseDate(a.getStartDate());
                if (!start.isBefore(currentLocalTime)) {
                    continue;
                }
                // Not accounting for late days yet
                Instant end = parseDate(a.getEndDate()); 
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
                    curEndTime = parseDate(timeEntries[0].getEndTime());
                }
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
            // Floor to midnight for consistency with actual points
            // Assume -1 course id for straight line
            points.add(new ChartPoint(startDate.with(LocalTime.MIN), expHours, -1, true));
            points.add(new ChartPoint(endDate.with(LocalTime.MIN), 0, -1, false));
            return points;
        }
        return null;
    }
 
    /*
     * I was thinking of adding a few more methods
     * 
     * public int updateStudyHrsRemaining(int hoursStudied)
     * public int getStudyHrsRemaining()
     * 
     */
}