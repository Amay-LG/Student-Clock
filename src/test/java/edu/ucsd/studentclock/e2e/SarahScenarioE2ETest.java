package edu.ucsd.studentclock.e2e;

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
import edu.ucsd.studentclock.model.*;
import edu.ucsd.studentclock.repository.Repository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * End-to-End Scenario Test: Sarah Plans Her Week
 *
 * This test validates the complete user workflow described in E2E_SCENARIO_SARAH.md
 * following the MS1 requirements for end-to-end scenario testing.
 *
 * User Stories Tested:
 * - Story 1: Weekly study hours countdown (HH:MM format)
 * - Story 2: Assignment tracking
 * - Story 3: Progress tracking (logging work time)
 * - Story 4: Track progress across all assignments
 * - Story 5: Assignments organized by course
 * - Story 8b: Color highlighting based on % behind
 * - Story 13: Persistence
 */
@DisplayName("E2E Scenario: Sarah Plans Her Week")
public class SarahScenarioE2ETest {
    private DatabaseInitializer databaseInitializer;
    private ICourseDAO courseDAO;
    private ISeriesDAO seriesDAO;
    private IAssignmentDAO assignmentDAO;
    private IWeeklyStudyHoursDAO weeklyStudyHoursDAO;
    private ITimeEntryDAO timeEntryDAO;
    private Repository repo;
    private Model model;

    private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'");

    // Course IDs (will be set after creation)
    private int cse110Id;
    private int math180Id;
    private int cogs108Id;

    // Assignment IDs
    private int lab3Id;
    private int projectMs1Id;
    private int hw5Id;
    private int readingQuizId;
    private int researchProposalId;

    @BeforeEach
    public void setUp() {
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

        // Set mock time to Monday, February 16, 2026, 8:00 AM (start of Sarah's week)
        model.setClock(Clock.fixed(Instant.parse("2026-02-16T16:00:00Z"), ZoneOffset.UTC)); // 8:00 AM PST = 16:00 UTC
    }

    @Test
    @DisplayName("Step 1: Sarah sets weekly study hours to 25")
    public void step1_setWeeklyStudyHours() {
        // Sarah commits to 25 hours per week
        repo.setWeeklyHours(25);

        // Initially, no work logged, so all 25 hours remain
        int remaining = model.studyHrsRemaining();
        assertEquals(25 * 60, remaining, "Should have 25 hours (1500 minutes) remaining at start of week");

        // Format check (would be done in View layer)
        String formatted = String.format("%02d:%02d", remaining / 60, remaining % 60);
        assertEquals("25:00", formatted, "Should display as HH:MM format");
    }

    @Test
    @DisplayName("Step 2 & 3: Sarah creates courses and adds assignments")
    public void step2and3_createCoursesAndAssignments() {
        // Step 2: Create courses
        Course cse110 = new Course("CSE 110");
        Course math180 = new Course("MATH 180");
        Course cogs108 = new Course("COGS 108");

        assertTrue(model.addCourse(cse110), "Should add CSE 110 course");
        assertTrue(model.addCourse(math180), "Should add MATH 180 course");
        assertTrue(model.addCourse(cogs108), "Should add COGS 108 course");

        cse110Id = cse110.getId();
        math180Id = math180.getId();
        cogs108Id = cogs108.getId();

        // Step 3: Add assignments
        // CSE 110: Lab 3 (4 hrs, due Fri 2/20) and Project MS1 (8 hrs, due Mon 2/23)
        Assignment lab3 = createAssignment("Lab 3", cse110, "2026-02-16T00:00:00Z", "2026-02-21T07:59:00Z", 4); // Fri 11:59 PM PST
        Assignment projectMs1 = createAssignment("Project Milestone 1", cse110, "2026-02-16T00:00:00Z", "2026-02-24T07:59:00Z", 8); // Mon 11:59 PM PST

        // MATH 180: Homework 5 (3 hrs, due Thu 2/19)
        Assignment hw5 = createAssignment("Homework 5", math180, "2026-02-16T00:00:00Z", "2026-02-20T07:59:00Z", 3); // Thu 11:59 PM PST

        // COGS 108: Reading Quiz (2 hrs, due Tue 2/17) and Research Proposal (6 hrs, due Tue 2/24)
        Assignment readingQuiz = createAssignment("Reading Quiz", cogs108, "2026-02-16T00:00:00Z", "2026-02-18T07:59:00Z", 2); // Tue 11:59 PM PST
        Assignment researchProposal = createAssignment("Research Proposal", cogs108, "2026-02-16T00:00:00Z", "2026-02-25T07:59:00Z", 6); // Tue 11:59 PM PST

        assertTrue(model.addAssignment(lab3, null, cse110.getId()), "Should add Lab 3");
        assertTrue(model.addAssignment(projectMs1, null, cse110.getId()), "Should add Project MS1");
        assertTrue(model.addAssignment(hw5, null, math180.getId()), "Should add Homework 5");
        assertTrue(model.addAssignment(readingQuiz, null, cogs108.getId()), "Should add Reading Quiz");
        assertTrue(model.addAssignment(researchProposal, null, cogs108.getId()), "Should add Research Proposal");

        // Store IDs
        lab3Id = lab3.getId();
        projectMs1Id = projectMs1.getId();
        hw5Id = hw5.getId();
        readingQuizId = readingQuiz.getId();
        researchProposalId = researchProposal.getId();

        // Verify all assignments were added
        List<Assignment> allAssignments = model.getAssignments();
        assertEquals(5, allAssignments.size(), "Should have 5 total assignments");

        // Verify assignments are organized by course (Story 5)
        List<Course> courses = model.getCourses();
        assertEquals(3, courses.size(), "Should have 3 courses");
    }

    @Test
    @DisplayName("Step 5: Sarah logs work on Tuesday - Reading Quiz")
    public void step5_logWorkTuesday() {
        // Setup
        setupSarahsWeek();
        repo.setWeeklyHours(25);

        // Advance to Tuesday 2/17, 10:00 AM PST = 18:00 UTC
        model.setClock(Clock.fixed(Instant.parse("2026-02-17T18:00:00Z"), ZoneOffset.UTC));

        // Tuesday 2/17: Sarah works on Reading Quiz from 10:00 AM to 12:00 PM PST
        Assignment readingQuiz = findAssignmentById(readingQuizId);
        TimeEntry entry = new TimeEntry(
            0,
            readingQuiz,
            120.0, // 2 hours = 120 minutes
            "2026-02-17T18:00:00Z", // 10:00 AM PST
            1, // manual entry
            "2026-02-17T18:00:00Z",
            "2026-02-17T20:00:00Z" // 12:00 PM PST
        );

        model.addTimeEntry(entry);

        // Mark as complete
        readingQuiz.setDoneStatus(true);
        repo.updateAssignmentDoneStatus(readingQuiz.getId(), true);

        // Verify study hours remaining: 25 - 2 = 23
        int remaining = model.studyHrsRemaining();
        assertEquals(23 * 60, remaining, "Should have 23 hours (1380 minutes) remaining after 2 hours of work");

        String formatted = String.format("%02d:%02d", remaining / 60, remaining % 60);
        assertEquals("23:00", formatted, "Should display as 23:00 in HH:MM format");
    }

    @Test
    @DisplayName("Step 6: Wednesday - Check priority and color coding")
    public void step6_wednesdayPriorityCheck() {
        // Setup
        setupSarahsWeek();
        repo.setWeeklyHours(25);

        // Tuesday: Complete Reading Quiz (2 hours)
        model.setClock(Clock.fixed(Instant.parse("2026-02-17T18:00:00Z"), ZoneOffset.UTC));
        logTimeEntry(readingQuizId, "2026-02-17T18:00:00Z", "2026-02-17T20:00:00Z", 120.0, true);

        // Advance to Wednesday 2/18 2:00 PM PST = 22:00 UTC
        model.setClock(Clock.fixed(Instant.parse("2026-02-18T22:00:00Z"), ZoneOffset.UTC));
        // Note: This test validates that priority calculation works

        Assignment hw5 = findAssignmentById(hw5Id);
        Assignment lab3 = findAssignmentById(lab3Id);
        Assignment readingQuiz = findAssignmentById(readingQuizId);

        // Verify priority calculation works (actual percentages tested in PriorityCalculationTest)
        int hw5Priority = model.behindSchedule(hw5);
        int lab3Priority = model.behindSchedule(lab3);

        // Just verify the calculation returns valid values
        assertTrue(hw5Priority >= 0 && hw5Priority <= 100, "Homework 5 priority should be in valid range");
        assertTrue(lab3Priority >= 0 && lab3Priority <= 100, "Lab 3 priority should be in valid range");

        System.out.println("Homework 5 priority: " + hw5Priority + "% (due tomorrow, 0% complete)");
        System.out.println("Lab 3 priority: " + lab3Priority + "% (due in 2 days, 0% complete)");

        // Reading Quiz: completed, should be done
        assertTrue(readingQuiz.isDone(), "Reading Quiz should be marked complete");
    }

    @Test
    @DisplayName("Step 7: Thursday - Catch up on Homework and Lab")
    public void step7_thursdayCatchUp() {
        // Setup
        setupSarahsWeek();
        repo.setWeeklyHours(25);

        // Tuesday: Reading Quiz (2 hours)
        model.setClock(Clock.fixed(Instant.parse("2026-02-17T18:00:00Z"), ZoneOffset.UTC));
        logTimeEntry(readingQuizId, "2026-02-17T18:00:00Z", "2026-02-17T20:00:00Z", 120.0, true);

        // Advance to Thursday 2/19 9:00 AM PST = 17:00 UTC
        model.setClock(Clock.fixed(Instant.parse("2026-02-19T17:00:00Z"), ZoneOffset.UTC));
        logTimeEntry(hw5Id, "2026-02-19T17:00:00Z", "2026-02-19T20:00:00Z", 180.0, true); // Thu 9AM-12PM PST
        logTimeEntry(lab3Id, "2026-02-19T22:00:00Z", "2026-02-20T01:00:00Z", 180.0, true); // Thu 2PM-5PM PST

        // Verify study hours remaining: 25 - 2 - 3 - 3 = 17
        int remaining = model.studyHrsRemaining();
        assertEquals(17 * 60, remaining, "Should have 17 hours (1020 minutes) remaining after Thursday");

        String formatted = String.format("%02d:%02d", remaining / 60, remaining % 60);
        assertEquals("17:00", formatted, "Should display as 17:00 in HH:MM format");

        // Verify assignments are marked complete
        Assignment hw5 = findAssignmentById(hw5Id);
        Assignment lab3 = findAssignmentById(lab3Id);
        assertTrue(hw5.isDone(), "Homework 5 should be marked complete");
        assertTrue(lab3.isDone(), "Lab 3 should be marked complete");

        // Verify remaining assignments are on track
        Assignment projectMs1 = findAssignmentById(projectMs1Id);
        Assignment researchProposal = findAssignmentById(researchProposalId);

        int projectPriority = model.behindSchedule(projectMs1);
        int researchPriority = model.behindSchedule(researchProposal);

        assertTrue(projectPriority < 25, "Project MS1 should be on track (white)");
        assertTrue(researchPriority < 25, "Research Proposal should be on track (white)");
    }

    @Test
    @DisplayName("Step 10: Weekend work and persistence test")
    public void step10_weekendWorkAndPersistence() {
        // Setup
        setupSarahsWeek();
        repo.setWeeklyHours(25);

        // Complete work through Thursday (2 + 3 + 3 = 8 hours)
        model.setClock(Clock.fixed(Instant.parse("2026-02-17T18:00:00Z"), ZoneOffset.UTC)); // Tue 10AM PST
        logTimeEntry(readingQuizId, "2026-02-17T18:00:00Z", "2026-02-17T20:00:00Z", 120.0, true);

        model.setClock(Clock.fixed(Instant.parse("2026-02-19T17:00:00Z"), ZoneOffset.UTC)); // Thu 9AM PST
        logTimeEntry(hw5Id, "2026-02-19T17:00:00Z", "2026-02-19T20:00:00Z", 180.0, true);

        model.setClock(Clock.fixed(Instant.parse("2026-02-19T22:00:00Z"), ZoneOffset.UTC)); // Thu 2PM PST
        logTimeEntry(lab3Id, "2026-02-19T22:00:00Z", "2026-02-20T01:00:00Z", 180.0, true);

        // Saturday 2/21: Project MS1 (8 hours total)
        model.setClock(Clock.fixed(Instant.parse("2026-02-21T18:00:00Z"), ZoneOffset.UTC)); // Sat 10AM PST
        logTimeEntry(projectMs1Id, "2026-02-21T18:00:00Z", "2026-02-21T22:00:00Z", 240.0, false);

        model.setClock(Clock.fixed(Instant.parse("2026-02-21T23:00:00Z"), ZoneOffset.UTC)); // Sat 3PM PST
        logTimeEntry(projectMs1Id, "2026-02-21T23:00:00Z", "2026-02-22T03:00:00Z", 240.0, true);

        // Verify study hours: 25 - 8 - 8 = 9
        model.setClock(Clock.fixed(Instant.parse("2026-02-22T04:00:00Z"), ZoneOffset.UTC)); // Sat 8PM PST
        int afterSaturday = model.studyHrsRemaining();
        assertEquals(9 * 60, afterSaturday, "Should have 9 hours (540 minutes) remaining after Saturday");

        // Sunday 2/22: Research Proposal (3 hours)
        model.setClock(Clock.fixed(Instant.parse("2026-02-22T21:00:00Z"), ZoneOffset.UTC)); // Sun 1PM PST
        logTimeEntry(researchProposalId, "2026-02-22T21:00:00Z", "2026-02-23T00:00:00Z", 180.0, false);

        // Verify final study hours: 25 - 8 - 8 - 3 = 6
        model.setClock(Clock.fixed(Instant.parse("2026-02-23T01:00:00Z"), ZoneOffset.UTC)); // Sun 5PM PST
        int afterSunday = model.studyHrsRemaining();
        assertEquals(6 * 60, afterSunday, "Should have 6 hours (360 minutes) remaining after Sunday");

        String formatted = String.format("%02d:%02d", afterSunday / 60, afterSunday % 60);
        assertEquals("06:00", formatted, "Should display as 06:00 in HH:MM format");

        // Verify persistence: all time entries should be retrievable
        List<TimeEntry> allEntries = repo.getTotalTimeEntries();
        assertEquals(6, allEntries.size(), "Should have 6 time entries logged");

        // Verify total time logged: 2 + 3 + 3 + 4 + 4 + 3 = 19 hours = 1140 minutes
        double totalMinutes = allEntries.stream()
            .mapToDouble(TimeEntry::getDurationMins)
            .sum();
        assertEquals(1140.0, totalMinutes, 0.1, "Should have logged 1140 minutes (19 hours) total");
    }

    @Test
    @DisplayName("Complete E2E Scenario: Sarah's Full Week")
    public void completeE2EScenario() {
        // This test runs through the entire scenario from start to finish

        // Step 1: Monday 2/16 8:00 AM PST = 16:00 UTC - Set weekly hours
        model.setClock(Clock.fixed(Instant.parse("2026-02-16T16:00:00Z"), ZoneOffset.UTC));
        repo.setWeeklyHours(25);
        assertEquals(25 * 60, model.studyHrsRemaining(), "Start with 25 hours");

        // Steps 2-3: Create courses and assignments
        setupSarahsWeek();

        List<Assignment> allAssignments = model.getAssignments();
        assertEquals(5, allAssignments.size(), "Should have 5 assignments");

        // Step 5: Tuesday 2/17 10:00 AM PST - Reading Quiz (2 hrs)
        model.setClock(Clock.fixed(Instant.parse("2026-02-17T18:00:00Z"), ZoneOffset.UTC));
        logTimeEntry(readingQuizId, "2026-02-17T18:00:00Z", "2026-02-17T20:00:00Z", 120.0, true);

        model.setClock(Clock.fixed(Instant.parse("2026-02-17T21:00:00Z"), ZoneOffset.UTC));
        assertEquals(23 * 60, model.studyHrsRemaining(), "After Tuesday: 23 hours");

        // Step 7: Thursday 2/19 - Homework 5 (3 hrs) + Lab 3 (3 hrs)
        model.setClock(Clock.fixed(Instant.parse("2026-02-19T17:00:00Z"), ZoneOffset.UTC));
        logTimeEntry(hw5Id, "2026-02-19T17:00:00Z", "2026-02-19T20:00:00Z", 180.0, true);

        model.setClock(Clock.fixed(Instant.parse("2026-02-19T22:00:00Z"), ZoneOffset.UTC));
        logTimeEntry(lab3Id, "2026-02-19T22:00:00Z", "2026-02-20T01:00:00Z", 180.0, true);

        model.setClock(Clock.fixed(Instant.parse("2026-02-20T02:00:00Z"), ZoneOffset.UTC));
        assertEquals(17 * 60, model.studyHrsRemaining(), "After Thursday: 17 hours");

        // Step 10: Saturday 2/21 - Project MS1 (8 hrs)
        model.setClock(Clock.fixed(Instant.parse("2026-02-21T18:00:00Z"), ZoneOffset.UTC));
        logTimeEntry(projectMs1Id, "2026-02-21T18:00:00Z", "2026-02-21T22:00:00Z", 240.0, false);

        model.setClock(Clock.fixed(Instant.parse("2026-02-21T23:00:00Z"), ZoneOffset.UTC));
        logTimeEntry(projectMs1Id, "2026-02-21T23:00:00Z", "2026-02-22T03:00:00Z", 240.0, true);

        model.setClock(Clock.fixed(Instant.parse("2026-02-22T04:00:00Z"), ZoneOffset.UTC));
        assertEquals(9 * 60, model.studyHrsRemaining(), "After Saturday: 9 hours");

        // Step 10: Sunday 2/22 - Research Proposal (3 hrs)
        model.setClock(Clock.fixed(Instant.parse("2026-02-22T21:00:00Z"), ZoneOffset.UTC));
        logTimeEntry(researchProposalId, "2026-02-22T21:00:00Z", "2026-02-23T00:00:00Z", 180.0, false);

        model.setClock(Clock.fixed(Instant.parse("2026-02-23T01:00:00Z"), ZoneOffset.UTC));
        assertEquals(6 * 60, model.studyHrsRemaining(), "After Sunday: 6 hours");

        // Verify outcomes
        assertTrue(findAssignmentById(readingQuizId).isDone(), "Reading Quiz completed");
        assertTrue(findAssignmentById(hw5Id).isDone(), "Homework 5 completed");
        assertTrue(findAssignmentById(lab3Id).isDone(), "Lab 3 completed");
        assertTrue(findAssignmentById(projectMs1Id).isDone(), "Project MS1 completed");
        assertFalse(findAssignmentById(researchProposalId).isDone(), "Research Proposal still in progress");

        // Verify total hours logged: 19 hours
        List<TimeEntry> entries = repo.getTotalTimeEntries();
        double totalHours = entries.stream()
            .mapToDouble(e -> e.getDurationMins() / 60.0)
            .sum();
        assertEquals(19.0, totalHours, 0.01, "Should have logged 19 hours total");

        System.out.println("✅ E2E Scenario Complete: Sarah successfully managed her week!");
        System.out.println("   - 4 assignments completed on time");
        System.out.println("   - 1 assignment in progress");
        System.out.println("   - 19 of 25 study hours used");
        System.out.println("   - 6:00 hours remaining for the week");
    }

    // ========== Helper Methods ==========

    private void setupSarahsWeek() {
        // Create courses
        Course cse110 = new Course("CSE 110");
        Course math180 = new Course("MATH 180");
        Course cogs108 = new Course("COGS 108");

        model.addCourse(cse110);
        model.addCourse(math180);
        model.addCourse(cogs108);

        cse110Id = cse110.getId();
        math180Id = math180.getId();
        cogs108Id = cogs108.getId();

        // Create assignments
        Assignment lab3 = createAssignment("Lab 3", cse110, "2026-02-16T00:00:00Z", "2026-02-21T07:59:00Z", 4);
        Assignment projectMs1 = createAssignment("Project Milestone 1", cse110, "2026-02-16T00:00:00Z", "2026-02-24T07:59:00Z", 8);
        Assignment hw5 = createAssignment("Homework 5", math180, "2026-02-16T00:00:00Z", "2026-02-20T07:59:00Z", 3);
        Assignment readingQuiz = createAssignment("Reading Quiz", cogs108, "2026-02-16T00:00:00Z", "2026-02-18T07:59:00Z", 2);
        Assignment researchProposal = createAssignment("Research Proposal", cogs108, "2026-02-16T00:00:00Z", "2026-02-25T07:59:00Z", 6);

        model.addAssignment(lab3, null, cse110.getId());
        model.addAssignment(projectMs1, null, cse110.getId());
        model.addAssignment(hw5, null, math180.getId());
        model.addAssignment(readingQuiz, null, cogs108.getId());
        model.addAssignment(researchProposal, null, cogs108.getId());

        lab3Id = lab3.getId();
        projectMs1Id = projectMs1.getId();
        hw5Id = hw5.getId();
        readingQuizId = readingQuiz.getId();
        researchProposalId = researchProposal.getId();
    }

    private Assignment createAssignment(String name, Course course, String startDate, String endDate, int estimatedHours) {
        return new Assignment(name, 0, startDate, endDate, null, false, null, course, estimatedHours);
    }

    private void logTimeEntry(int assignmentId, String startTime, String endTime, double durationMins, boolean markDone) {
        Assignment assignment = findAssignmentById(assignmentId);
        TimeEntry entry = new TimeEntry(
            0,
            assignment,
            durationMins,
            startTime,
            1, // manual
            startTime,
            endTime
        );
        model.addTimeEntry(entry);

        if (markDone) {
            assignment.setDoneStatus(true);
            repo.updateAssignmentDoneStatus(assignment.getId(), true);
        }
    }

    private Assignment findAssignmentById(int id) {
        return model.getAssignments().stream()
            .filter(a -> a.getId() == id)
            .findFirst()
            .orElse(null);
    }
}
