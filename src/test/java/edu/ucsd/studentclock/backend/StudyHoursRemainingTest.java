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

import static org.junit.jupiter.api.Assertions.*;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;

public class StudyHoursRemainingTest {
    private DatabaseInitializer databaseInitializer;
    private ICourseDAO courseDAO;
    private ISeriesDAO seriesDAO;
    private IAssignmentDAO assignmentDAO;
    private IWeeklyStudyHoursDAO weeklyStudyHoursDAO;
    private ITimeEntryDAO timeEntryDAO;
    private Repository repo;
    private Model model;
    private Course course;
    private Assignment assignment;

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
        model.addWeeklyHours();

        course = new Course("CSE 110", 0);
        model.addCourse(course);

        assignment = new Assignment(
            "Homework 1", 0,
            "2026-02-16T09:00:00",
            "2026-02-28T23:59:00",
            null, false, null, course, 10
        );
        model.addAssignment(assignment, (Integer) null, course.getId());
    }

    // ==========================================
    // BASIC FUNCTIONALITY TESTS
    // ==========================================

    @Test
    @DisplayName("Study hours remaining equals weekly hours when no time entries exist")
    void testNoTimeEntries() {
        model.setWeeklyHours(30);

        int remaining = model.studyHrsRemaining();

        assertEquals(1800, remaining, "Should return full weekly hours when no time logged");
    }

    @Test
    @DisplayName("Study hours remaining returns 0 when weekly hours is 0")
    void testZeroWeeklyHours() {
        model.setWeeklyHours(0);

        int remaining = model.studyHrsRemaining();

        assertEquals(0, remaining, "Should return 0 when weekly commitment is 0");
    }

    @Test
    @DisplayName("Study hours decreases when time entry is logged this week")
    void testSingleTimeEntryThisWeek() {
        model.setWeeklyHours(30);

        // Create time entry from this week
        ZoneId pstZone = ZoneId.of("America/Los_Angeles");
        LocalDateTime now = LocalDateTime.now(pstZone);
        String startTime = now.minusHours(2).toString();
        String endTime = now.toString();

        TimeEntry entry = new TimeEntry(
            0, assignment, 120.0, // 2 hours = 120 minutes
            now.toString(), 1, startTime, endTime
        );
        model.addTimeEntry(entry);

        int remaining = model.studyHrsRemaining();

        assertEquals(1680, remaining, "Should subtract 2 hours from weekly commitment");
    }

    @Test
    @DisplayName("Multiple time entries this week accumulate correctly")
    void testMultipleTimeEntriesThisWeek() {
        model.setWeeklyHours(30);

        ZoneId pstZone = ZoneId.of("America/Los_Angeles");
        LocalDateTime now = LocalDateTime.now(pstZone);

        // Entry 1: 3 hours = 180 minutes
        TimeEntry entry1 = new TimeEntry(
            0, assignment, 180.0,
            now.toString(), 1,
            now.minusHours(3).toString(),
            now.toString()
        );

        // Entry 2: 2.5 hours = 150 minutes
        TimeEntry entry2 = new TimeEntry(
            0, assignment, 150.0,
            now.toString(), 1,
            now.minusHours(5).toString(),
            now.minusHours(2).toString()
        );

        model.addTimeEntry(entry1);
        model.addTimeEntry(entry2);

        int remaining = model.studyHrsRemaining();

        // Total: 180 + 150 = 330 minutes = 5.5 hours, round up 
        // 30 - 6 = 24
        assertEquals(1470, remaining, "Should subtract total hours from both entries");
    }

    // ==========================================
    // WEEK BOUNDARY TESTS
    // ==========================================

    @Test
    @DisplayName("Time entries from previous week do not affect current week")
    void testTimeEntryFromLastWeek() {
        model.setWeeklyHours(30);

        // Get start of this week (Monday) in PST
        ZoneId pstZone = ZoneId.of("America/Los_Angeles");
        LocalDateTime now = LocalDateTime.now(pstZone);
        LocalDateTime startOfWeek = now.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                                       .withHour(0).withMinute(0).withSecond(0);

        // Create entry from last week (before Monday)
        String lastWeekTime = startOfWeek.minusDays(2).toString();

        TimeEntry entry = new TimeEntry(
            0, assignment, 300.0, // 5 hours
            lastWeekTime, 1,
            lastWeekTime,
            startOfWeek.minusDays(2).plusHours(5).toString()
        );
        model.addTimeEntry(entry);

        int remaining = model.studyHrsRemaining();

        assertEquals(1800, remaining, "Last week's entries should not affect this week");
    }

    @Test
    @DisplayName("Time entry exactly at start of week is included")
    void testTimeEntryAtWeekStart() {
        model.setWeeklyHours(30);

        // Get exactly Monday at 00:00 in PST
        ZoneId pstZone = ZoneId.of("America/Los_Angeles");
        LocalDateTime now = LocalDateTime.now(pstZone);
        LocalDateTime mondayMidnight = now.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                                          .withHour(0).withMinute(0).withSecond(0);

        String startTime = mondayMidnight.atZone(pstZone).toInstant().toString();
        String endTime = mondayMidnight.plusHours(2).atZone(pstZone).toInstant().toString();

        TimeEntry entry = new TimeEntry(
            0, assignment, 120.0, // 2 hours
            startTime, 1,
            startTime,
            endTime
        );
        model.addTimeEntry(entry);

        int remaining = model.studyHrsRemaining();

        assertEquals(1680, remaining, "Entry at week start should be included");
    }

    @Test
    @DisplayName("Mix of current and previous week entries")
    void testMixedWeekEntries() {
        model.setWeeklyHours(40);

        ZoneId pstZone = ZoneId.of("America/Los_Angeles");
        LocalDateTime now = LocalDateTime.now(pstZone);
        LocalDateTime startOfWeek = now.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                                       .withHour(0).withMinute(0).withSecond(0);

        // Last week entry - 5 hours (should be ignored)
        TimeEntry lastWeek = new TimeEntry(
            0, assignment, 300.0,
            startOfWeek.minusDays(3).toString(), 1,
            startOfWeek.minusDays(3).toString(),
            startOfWeek.minusDays(3).plusHours(5).toString()
        );

        // This week entry - 3 hours (should count)
        TimeEntry thisWeek = new TimeEntry(
            0, assignment, 180.0,
            now.toString(), 1,
            now.minusHours(3).toString(),
            now.toString()
        );

        model.addTimeEntry(lastWeek);
        model.addTimeEntry(thisWeek);

        int remaining = model.studyHrsRemaining();

        assertEquals(2220, remaining, "Should only subtract this week's 3 hours");
    }

    // ==========================================
    // EDGE CASE TESTS
    // ==========================================

    @Test
    @DisplayName("Study hours shows 0 when over commitment (not negative)")
    void testOverCommitmentShowsZero() {
        model.setWeeklyHours(20);

        ZoneId pstZone = ZoneId.of("America/Los_Angeles");
        LocalDateTime now = LocalDateTime.now(pstZone);

        // Log 25 hours this week (using shorter time span to stay within current week)
        // Entry 1: 15 hours
        TimeEntry entry1 = new TimeEntry(
            0, assignment, 900.0,
            now.toString(), 1,
            now.minusHours(2).toString(),
            now.minusHours(1).toString()
        );

        // Entry 2: 10 hours
        TimeEntry entry2 = new TimeEntry(
            0, assignment, 600.0,
            now.toString(), 1,
            now.minusHours(4).toString(),
            now.minusHours(3).toString()
        );

        model.addTimeEntry(entry1);
        model.addTimeEntry(entry2);

        int remaining = model.studyHrsRemaining();

        // 900 + 600 = 1500 minutes = 25 hours
        // 20 - 25 would be -5, but should show 0
        assertEquals(0, remaining, "Should show 0 hours when over commitment, not negative");
    }




    // ==========================================
    // MULTIPLE ASSIGNMENTS TEST
    // ==========================================

    @Test
    @DisplayName("Time entries across multiple assignments are summed")
    void testMultipleAssignments() {
        model.setWeeklyHours(30);

        // Create second assignment
        Assignment assignment2 = new Assignment(
            "Homework 2", 0,
            "2026-02-17T09:00:00",
            "2026-02-28T23:59:00",
            null, false, null, course, 8
        );
        model.addAssignment(assignment2, (Integer) null, course.getId());

        ZoneId pstZone = ZoneId.of("America/Los_Angeles");
        LocalDateTime now = LocalDateTime.now(pstZone);

        // Entry for assignment 1: 2 hours
        TimeEntry entry1 = new TimeEntry(
            0, assignment, 120.0,
            now.toString(), 1,
            now.minusHours(2).toString(),
            now.toString()
        );

        // Entry for assignment 2: 3 hours
        TimeEntry entry2 = new TimeEntry(
            0, assignment2, 180.0,
            now.toString(), 1,
            now.minusHours(3).toString(),
            now.toString()
        );

        model.addTimeEntry(entry1);
        model.addTimeEntry(entry2);

        int remaining = model.studyHrsRemaining();

        assertEquals(1500, remaining, "Should sum hours across all assignments");
    }
}