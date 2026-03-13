package edu.ucsd.studentclock.backend;                                                                         

import edu.ucsd.studentclock.model.Model;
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
import edu.ucsd.studentclock.util.TimeFormatter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

public class MockTimeTest {
    private DatabaseInitializer databaseInitializer;
    private ICourseDAO courseDAO;
    private ISeriesDAO seriesDAO;
    private IAssignmentDAO assignmentDAO;
    private IWeeklyStudyHoursDAO weeklyStudyHoursDAO;
    private ITimeEntryDAO timeEntryDAO;
    private Repository repo;
    private Model model;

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
    }

    // BDD Scenario 1: Injecting a fixed clock

    @Test
    @DisplayName("Injecting a fixed clock makes getTime() return that instant")
    void testFixedClockReturnsFixedInstant() {
        Instant fixed = Instant.parse("2026-02-16T16:00:00Z");
        model.setClock(Clock.fixed(fixed, ZoneOffset.UTC));
        assertEquals("2026-02-16T16:00:00Z", model.getTime());
    }

    @Test
    @DisplayName("Fixed clock formats to correct PST display string")
    void testFixedClockFormatsCorrectly() {
        // 2026-02-16T16:00:00Z => February 16, 2026 08:00 PST
        model.setClock(Clock.fixed(Instant.parse("2026-02-16T16:00:00Z"), ZoneOffset.UTC));
        String formatted = TimeFormatter.formatTimeFullToPst(model.getTime());
        assertEquals("February 16, 2026 08:00", formatted);
    }

    @Test
    @DisplayName("Setting fixed clock twice uses the second value")
    void testSettingClockTwiceUsesSecondValue() {
        model.setClock(Clock.fixed(Instant.parse("2026-02-16T16:00:00Z"), ZoneOffset.UTC));
        model.setClock(Clock.fixed(Instant.parse("2026-03-01T20:00:00Z"), ZoneOffset.UTC));
        assertEquals("2026-03-01T20:00:00Z", model.getTime());
        String formatted = TimeFormatter.formatTimeFullToPst(model.getTime());
        assertEquals("March 1, 2026 12:00", formatted);
    }

    // BDD Scenario 2: Restoring real time

    @Test
    @DisplayName("Restoring systemDefaultZone makes getTime() return live time")
    void testRestoringRealClockReturnsLiveTime() {
        model.setClock(Clock.fixed(Instant.parse("2026-02-16T16:00:00Z"), ZoneOffset.UTC));
        model.setClock(Clock.systemDefaultZone());
        String liveTime = model.getTime();
        assertNotEquals("2026-02-16T16:00:00Z", liveTime);
        assertDoesNotThrow(() -> Instant.parse(liveTime));
    }

    @Test
    @DisplayName("Default clock (no injection) returns a valid parseable instant")
    void testDefaultClockReturnsParseable() {
        assertDoesNotThrow(() -> Instant.parse(model.getTime()));
    }

    // Formatting edge cases

    @Test
    @DisplayName("Midnight UTC crosses date boundary: displays correct PST date")
    void testMidnightUTCDisplaysCorrectPSTDate() {
        // 2026-02-17T00:00:00Z => February 16, 2026 16:00 PST (NOT Feb 17)
        model.setClock(Clock.fixed(Instant.parse("2026-02-17T00:00:00Z"), ZoneOffset.UTC));
        String formatted = TimeFormatter.formatTimeFullToPst(model.getTime());
        assertEquals("February 16, 2026 16:00", formatted);
    }

    @Test
    @DisplayName("Single-digit day formats without a leading zero")
    void testSingleDigitDayNoLeadingZero() {
        model.setClock(Clock.fixed(Instant.parse("2026-02-06T16:00:00Z"), ZoneOffset.UTC));
        String formatted = TimeFormatter.formatTimeFullToPst(model.getTime());
        assertEquals("February 6, 2026 08:00", formatted);
    }

    @Test
    @DisplayName("DST spring forward: time after 2 AM on March 8 uses UTC-7 (PDT)")
    void testDSTSpringForward() {
        model.setClock(Clock.fixed(Instant.parse("2026-03-08T10:00:00Z"), ZoneOffset.UTC));
        String formatted = TimeFormatter.formatTimeFullToPst(model.getTime());
        assertEquals("March 8, 2026 03:00", formatted);
    }

    @Test
    @DisplayName("Malformed input to TimeFormatter returns the raw string")
    void testMalformedInputReturnsRawString() {
        String bad = "not-a-date";
        String result = TimeFormatter.formatTimeFullToPst(bad);
        assertEquals(bad, result);
    }
}