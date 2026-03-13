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

import java.time.LocalDateTime;
import java.util.List;

public class TimeEntryTest {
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

        course = new Course("CSE 110", 0);
        model.addCourse(course);

        assignment = new Assignment(
            "Homework 1", 0,
            "2026-02-16T09:00:00",
            "2026-02-20T23:59:00",
            null, false, null, course, 10
        );
        model.addAssignment(assignment, (Integer) null, course.getId());
    }

    // Helper method to create TimeEntry with proper start/end times
    private TimeEntry createTimeEntry(Assignment a, double durationMins, int isManual) {
        String startTime = LocalDateTime.now().toString();
        String endTime = LocalDateTime.now().plusMinutes((long) durationMins).toString();
        return new TimeEntry(0, a, durationMins, LocalDateTime.now().toString(), isManual, startTime, endTime);
    }

    // ==========================================
    // 1. IN-MEMORY ACCUMULATION TESTS
    // ==========================================

    @Test
    @DisplayName("Assignment should start with 0 minutes worked")
    void testInitialMinutesWorkedIsZero() {
        assertEquals(0.0, assignment.getTotalMinutesWorked());
    }

    @Test
    @DisplayName("Adding a time entry updates totalMinutesWorked in memory")
    void testAddTimeEntryUpdatesMinutes() {
        TimeEntry entry = new TimeEntry(0, assignment, 90.0, LocalDateTime.now().toString(), 1, "2026-02-20T14:00:00", "2026-02-20T15:30:00");
        model.addTimeEntry(entry);

        assertEquals(90.0, assignment.getTotalMinutesWorked());
    }

    @Test
    @DisplayName("Multiple time entries accumulate correctly")
    void testMultipleEntriesAccumulate() {
        TimeEntry entry1 = new TimeEntry(0, assignment, 60.0, LocalDateTime.now().toString(), 1, "2026-02-20T14:00:00", "2026-02-20T15:00:00");
        TimeEntry entry2 = new TimeEntry(0, assignment, 45.0, LocalDateTime.now().toString(), 0, "2026-02-20T15:00:00", "2026-02-20T15:45:00");
        model.addTimeEntry(entry1);
        model.addTimeEntry(entry2);

        assertEquals(105.0, assignment.getTotalMinutesWorked());
    }

    @Test
    @DisplayName("getTotalHoursWorked returns correct integer hours")
    void testGetTotalHoursWorked() {
        TimeEntry entry = new TimeEntry(0, assignment, 150.0, LocalDateTime.now().toString(), 1, "2026-02-20T13:00:00", "2026-02-20T15:30:00");
        model.addTimeEntry(entry);

        assertEquals(2, assignment.getTotalHoursWorked()); // 150 mins = 2h 30m
    }

    @Test
    @DisplayName("getRemainingMinutes returns correct leftover minutes")
    void testGetRemainingMinutes() {
        TimeEntry entry = new TimeEntry(0, assignment, 150.0, LocalDateTime.now().toString(), 1, "2026-02-20T13:00:00", "2026-02-20T15:30:00");
        model.addTimeEntry(entry);

        assertEquals(30, assignment.getRemainingMinutes()); // 150 mins = 2h 30m
    }

    // ==========================================
    // 2. DATABASE PERSISTENCE TESTS
    // ==========================================

    @Test
    @DisplayName("Manual time entry persists to the database")
    void testManualEntryPersists() {
        TimeEntry entry = new TimeEntry(0, assignment, 60.0, LocalDateTime.now().toString(), 1, "2026-02-20T14:00:00", "2026-02-20T15:00:00");
        model.addTimeEntry(entry);

        List<TimeEntry> entries = model.getTimeEntriesByAssignment(assignment.getId());
        assertEquals(1, entries.size());
        assertEquals(60.0, entries.get(0).getDurationMins());
        assertEquals(1, entries.get(0).isManual());
    }

    @Test
    @DisplayName("Timer-based time entry persists to the database")
    void testTimerEntryPersists() {
        TimeEntry entry = new TimeEntry(0, assignment, 30.0, LocalDateTime.now().toString(), 0, "2026-02-20T10:30:00", "2026-02-20T11:00:00");
        model.addTimeEntry(entry);

        List<TimeEntry> entries = model.getTimeEntriesByAssignment(assignment.getId());
        assertEquals(1, entries.size());
        assertEquals(30.0, entries.get(0).getDurationMins());
        assertEquals(0, entries.get(0).isManual());
    }

    @Test
    @DisplayName("Multiple entries all persist to the database")
    void testMultipleEntriesPersist() {
        model.addTimeEntry(new TimeEntry(0, assignment, 30.0, LocalDateTime.now().toString(), 0, "2026-02-20T10:00:00", "2026-02-20T10:30:00"));
        model.addTimeEntry(new TimeEntry(0, assignment, 45.0, LocalDateTime.now().toString(), 1, "2026-02-20T11:00:00", "2026-02-20T11:45:00"));
        model.addTimeEntry(new TimeEntry(0, assignment, 60.0, LocalDateTime.now().toString(), 1, "2026-02-20T14:00:00", "2026-02-20T15:00:00"));

        List<TimeEntry> entries = model.getTimeEntriesByAssignment(assignment.getId());
        assertEquals(3, entries.size());
    }

    @Test
    @DisplayName("getTimeEntriesByAssignment returns only entries for that assignment")
    void testEntriesScopedToAssignment() {
        Assignment other = new Assignment(
            "Homework 2", 0,
            "2026-02-16T09:00:00",
            "2026-02-20T23:59:00",
            null, false, null, course, 10
        );
        model.addAssignment(other, (Integer) null, course.getId());

        model.addTimeEntry(new TimeEntry(0, assignment, 60.0, LocalDateTime.now().toString(), 1, "2026-02-20T14:00:00", "2026-02-20T15:00:00"));
        model.addTimeEntry(new TimeEntry(0, other, 30.0, LocalDateTime.now().toString(), 1, "2026-02-20T16:00:00", "2026-02-20T16:30:00"));

        List<TimeEntry> entries = model.getTimeEntriesByAssignment(assignment.getId());
        assertEquals(1, entries.size());
        assertEquals(60.0, entries.get(0).getDurationMins());
    }

    @Test
    @DisplayName("No entries returns an empty list")
    void testNoEntriesReturnsEmptyList() {
        List<TimeEntry> entries = model.getTimeEntriesByAssignment(assignment.getId());
        assertNotNull(entries);
        assertEquals(0, entries.size());
    }
}