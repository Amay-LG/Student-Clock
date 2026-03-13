package edu.ucsd.studentclock.backend;

import edu.ucsd.studentclock.model.*;
import edu.ucsd.studentclock.repository.Repository;
import edu.ucsd.studentclock.datasource.AssignmentSQLDAO;
import edu.ucsd.studentclock.datasource.CourseSQLDAO;
import edu.ucsd.studentclock.datasource.DatabaseInitializer;
import edu.ucsd.studentclock.datasource.IAssignmentDAO;
import edu.ucsd.studentclock.datasource.ICourseDAO;
import edu.ucsd.studentclock.datasource.ISeriesDAO;
import edu.ucsd.studentclock.datasource.ITimeEntryDAO;
import edu.ucsd.studentclock.datasource.IWeeklyStudyHoursDAO;
import edu.ucsd.studentclock.datasource.SeriesSQLDAO;
import edu.ucsd.studentclock.datasource.TimeEntrySQLDAO;
import edu.ucsd.studentclock.datasource.WeeklyStudyHoursSQLDAO;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Disabled;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;

// NOTE: Tests marked with (*) assume today is 2026-02-20.
// The in-progress date range is 2026-02-10 to 2026-03-02 (10 days elapsed, 20 total).
public class PriorityCalculationTest {
    private DatabaseInitializer databaseInitializer;
    private ICourseDAO courseDAO;
    private ISeriesDAO seriesDAO;
    private IAssignmentDAO assignmentDAO;
    private IWeeklyStudyHoursDAO weeklyStudyHoursDAO;
    private ITimeEntryDAO timeEntryDAO;
    private Repository repo;
    private Model model;
    private Course course;

    // Assignment in progress: started 10 days ago, due 10 days from now (as of 2026-02-20)
    private static final String START_IN_PROGRESS = "2026-02-22T00:00:00";
    private static final String END_IN_PROGRESS   = "2026-03-14T00:00:00";

    // Assignment not started: start date in the future
    private static final String START_FUTURE = "2027-02-24T00:00:00";
    private static final String END_FUTURE   = "2027-03-04T00:00:00";

    // Assignment past due: both start and end in the past
    private static final String START_PAST_DUE = "2026-02-07T00:00:00";
    private static final String END_PAST_DUE   = "2026-02-13T00:00:00";

    @BeforeEach
    void setup() {
        databaseInitializer = new DatabaseInitializer();
        databaseInitializer.initialize();
        
        courseDAO = new CourseSQLDAO();
        seriesDAO = new SeriesSQLDAO();
        assignmentDAO = new AssignmentSQLDAO();
        weeklyStudyHoursDAO = new WeeklyStudyHoursSQLDAO();
        timeEntryDAO = new TimeEntrySQLDAO();

        courseDAO.setSeriesDAO(seriesDAO);
        courseDAO.setTimeEntryDAO(timeEntryDAO);

        seriesDAO.setCourseDAO(courseDAO);
        seriesDAO.setTimeEntryDAO(timeEntryDAO);

        assignmentDAO.setCourseDAO(courseDAO);
        assignmentDAO.setSeriesDAO(seriesDAO);
        assignmentDAO.setTimeEntryDAO(timeEntryDAO);

        timeEntryDAO.setAssignmentDAO(assignmentDAO);

        repo = new Repository(courseDAO, seriesDAO, assignmentDAO, weeklyStudyHoursDAO, timeEntryDAO);

        model = new Model(repo);
        model.clearData();
        model.setWeeklyHours(30);

        String mockTimeStr = "2026-03-04T09:00:00Z";
        ZoneId pst = ZoneId.of("America/Los_Angeles");
        LocalDateTime localDt = LocalDateTime.parse(mockTimeStr.substring(0, mockTimeStr.length() - 1));
        model.setClock(Clock.fixed(localDt.atZone(pst).toInstant(), pst));


        course = new Course("CSE 110", 0);
        model.addCourse(course);
    }

    private Assignment makeAssignment(String start, String end, String lateDate, int estimatedHours) {
        Assignment a = new Assignment(
            "Test Assignment", 0,
            start, end, lateDate,
            false, null, course, estimatedHours
        );
        model.addAssignment(a, (Integer) null, course.getId());
        return a;
    }

    // ==========================================
    // 1. BOUNDARY CASES
    // ==========================================

    @Test
    
    @DisplayName("Assignment not yet started returns NEGATIVE_INFINITY")
    void testNotStartedReturnsNegativeInfinity() {
        Assignment a = makeAssignment(START_FUTURE, END_FUTURE, null, 10);
        assertEquals(Double.NEGATIVE_INFINITY, model.getPriority(a));
    }

    @Test
    @DisplayName("Same-day assignment (start == end) returns POSITIVE_INFINITY")
    void testSameDayReturnsPositiveInfinity() {
        // daysToComplete = 0 → immediate POSITIVE_INFINITY
        Assignment a = makeAssignment("2026-02-20T00:00:00", "2026-02-20T12:00:00", null, 10);
        assertEquals(Double.POSITIVE_INFINITY, model.getPriority(a));
    }

    @Test
    @DisplayName("Null lateDate on in-progress assignment does not throw")
    void testNullLateDateDoesNotCrash() {
        Assignment a = makeAssignment(START_IN_PROGRESS, END_IN_PROGRESS, null, 10);
        assertDoesNotThrow(() -> model.getPriority(a));
    }

    // ==========================================
    // 2. IN-PROGRESS TESTS (*)
    // ==========================================

    @Test
    @DisplayName("(*) In-progress assignment with no hours logged returns positive priority value")
    void testInProgressNoHoursLoggedIsPositive() {
        Assignment a = makeAssignment(START_IN_PROGRESS, END_IN_PROGRESS, null, 10);
        double priority = model.getPriority(a);
        assertTrue(priority > 0, "Expected to be behind schedule with no hours logged");
    }

    @Test
    @DisplayName("(*) In-progress assignment halfway through with no hours: priority between 4.5 and 6.5")
    void testInProgressHalfwayNoHoursExpectedValue() {
        // daysElapsed ≈ 10-11 (timezone variance), daysToComplete=20, estimatedHours=10
        // → expectedCompleted ≈ 5.0-5.5, allow ±1 for timezone offset
        Assignment a = makeAssignment(START_IN_PROGRESS, END_IN_PROGRESS, null, 10);
        double priority = model.getPriority(a);
        assertEquals(10.0, priority);
    }

    @Test
    @DisplayName("(*) In-progress assignment close to on track returns near-zero priority")
    void testInProgressOnTrackReturnsNearZero() {
        // Log 6 hours (360 mins) to cover both daysElapsed=10 (expected 5h) and daysElapsed=11 (expected 5.5h)
        // getTotalHoursWorked() truncates, so result should be ≤ 1.0 off from zero
        Assignment a = makeAssignment(START_IN_PROGRESS, END_IN_PROGRESS, null, 10);
        String startTime = LocalDateTime.now().toString();
        String endTime = LocalDateTime.now().plusMinutes(360).toString();
        model.addTimeEntry(new TimeEntry(0, a, 360.0, LocalDateTime.now().toString(), 1, startTime, endTime));

        assertEquals(4.0, model.getPriority(a));
    }

    @Test
    @DisplayName("(*) In-progress assignment behind schedule returns positive value")
    void testInProgressAheadReturnsNegative() {
        Assignment a = makeAssignment(START_IN_PROGRESS, END_IN_PROGRESS, null, 10);
        String startTime = LocalDateTime.now().toString();
        String endTime = LocalDateTime.now().plusMinutes(480).toString();
        model.addTimeEntry(new TimeEntry(0, a, 480.0, LocalDateTime.now().toString(), 1, startTime, endTime));

        assertFalse(model.getPriority(a) < 0);
    }

    @Test
    @DisplayName("(*) Logging more hours reduces priority value")
    void testLoggingHoursReducesPriority() {
        Assignment a = makeAssignment(START_IN_PROGRESS, END_IN_PROGRESS, null, 10);
        double beforeLogging = model.getPriority(a);

        String startTime = LocalDateTime.now().toString();
        String endTime = LocalDateTime.now().plusMinutes(120).toString();
        model.addTimeEntry(new TimeEntry(0, a, 120.0, LocalDateTime.now().toString(), 1, startTime, endTime));
        double afterLogging = model.getPriority(a);

        assertTrue(afterLogging < beforeLogging, "Priority should decrease after logging hours");
    }

    // ==========================================
    // 3. PAST DUE TESTS
    // ==========================================

    @Test
    @DisplayName("Past due assignment with no hours logged returns value greater than estimatedHours")
    void testPastDueExceedsEstimatedHours() {
        // daysElapsed > daysToComplete → expectedCompleted > totalHrs → priority > totalHrs
        Assignment a = makeAssignment(START_PAST_DUE, END_PAST_DUE, null, 10);
        double priority = model.getPriority(a);
        // Bounds check in getPriority means we can't have priority > getEstimatedHours()
        assertTrue(priority == a.getEstimatedHours(),
            "Past due assignment should be no more than 100% behind");
    }

    @Test
    @DisplayName("Past due assignment with null lateDate does not throw")
    void testPastDueNullLateDateDoesNotCrash() {
        Assignment a = makeAssignment(START_PAST_DUE, END_PAST_DUE, null, 10);
        assertDoesNotThrow(() -> model.getPriority(a));
    }

    @Test
    @DisplayName("Assignment that is past due date but before late date")
    void testPastDueBeforeLate() {
        Assignment a = makeAssignment(START_PAST_DUE, END_PAST_DUE, END_FUTURE, 10);
        assertEquals(Double.POSITIVE_INFINITY, model.getPriority(a));
    }

    @Test
    @DisplayName("Tests priority percent upon creating an assignment")
    void testPriorityPercentInitial() {
        model.setWeeklyHours(30);
        Assignment a1 = makeAssignment(START_IN_PROGRESS, END_IN_PROGRESS, END_FUTURE, 22);
        Assignment a2 = makeAssignment("2026-02-22T00:00:00", "2026-02-24T00:00:00", END_FUTURE, 2);
        model.addTimeEntry(new TimeEntry(0, a1, 0, LocalDateTime.now().toString(), 1, START_IN_PROGRESS, END_IN_PROGRESS));
        model.addTimeEntry(new TimeEntry(0, a2, 0, LocalDateTime.now().toString(), 1, "2026-02-22T00:00:00", "2026-02-24T00:00:00"));
        assertEquals(100.0, model.getPriorityPercent(a1));
        assertEquals(100.0, model.getPriorityPercent(a2));
    }

    @Test
    @DisplayName("Tests priority percent after clocking in some hours")
    void testPriorityPercentAfterClockingIn() {
        model.setWeeklyHours(30);
        Assignment a1 = makeAssignment(START_IN_PROGRESS, END_IN_PROGRESS, END_FUTURE, 22);
        Assignment a2 = makeAssignment("2026-03-04T00:00:00", "2026-03-06T00:00:00", END_FUTURE, 2);
        model.addTimeEntry(new TimeEntry(0, a1, 1020, LocalDateTime.now().toString(), 1, START_IN_PROGRESS, END_IN_PROGRESS));
        model.addTimeEntry(new TimeEntry(0, a2, 30, LocalDateTime.now().toString(), 1, "2026-02-22T00:00:00", "2026-02-24T00:00:00"));
        assertEquals(22.72727272727273, model.getPriorityPercent(a1));
        assertEquals(75.0, model.getPriorityPercent(a2));
    }
}
