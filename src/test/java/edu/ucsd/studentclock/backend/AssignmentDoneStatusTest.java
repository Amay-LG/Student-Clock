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
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

// testing for mark-as-done functionality for assignments

public class AssignmentDoneStatusTest {
    private DatabaseInitializer databaseInitializer;
    private ICourseDAO courseDAO;
    private ISeriesDAO seriesDAO;
    private IAssignmentDAO assignmentDAO;
    private IWeeklyStudyHoursDAO weeklyStudyHoursDAO;
    private ITimeEntryDAO timeEntryDAO;
    private Repository repo;
    private Model model;
    private Course course;
    private Series series;
    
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

        course = new Course("CSE 110", 0);
        series = new Series("Programming Assignments", 0, course, 0);

        model.clearData();
        model.addCourse(course);
        model.addSeries(series, course);
    }

    // ========================================
    // 1. MODEL LAYER TESTS (Assignment.java)
    // ========================================

    @Test
    @DisplayName("Assignment created with isDone=false should return false")
    void testAssignmentCreatedAsNotDone() {
        Assignment assignment = new Assignment(
            "Homework 1",
            0,
            "2026-02-16T09:00:00",
            "2026-02-20T23:59:00",
            "2026-02-22T23:59:00",
            false,
            series,
            course,
            10
        );

        assertFalse(assignment.isDone());
    }

    @Test
    @DisplayName("Assignment created with isDone=true should return true")
    void testAssignmentCreatedAsDone() {
        Assignment assignment = new Assignment(
            "Homework 2",
            0,
            "2026-02-16T09:00:00",
            "2026-02-20T23:59:00",
            "2026-02-22T23:59:00",
            true,
            series,
            course,
            10
        );

        assertTrue(assignment.isDone());
    }

    @Test
    @DisplayName("Setting status from false to true should update the assignment")
    void testSetDoneStatusFromFalseToTrue() {
        Assignment assignment = new Assignment(
            "Homework 3",
            0,
            "2026-02-16T09:00:00",
            "2026-02-20T23:59:00",
            null,
            false,
            null,
            course,
            10
        );

        assertFalse(assignment.isDone());

        assignment.setDoneStatus(true);

        assertTrue(assignment.isDone());
    }

    @Test
    @DisplayName("Setting status from true to false should update the assignment")
    void testSetDoneStatusFromTrueToFalse() {
        Assignment assignment = new Assignment(
            "Homework 4",
            0,
            "2026-02-16T09:00:00",
            "2026-02-20T23:59:00",
            "2026-02-22T23:59:00",
            true,
            series,
            course,
            10
        );

        assertTrue(assignment.isDone());

        assignment.setDoneStatus(false);

        assertFalse(assignment.isDone());
    }

    @Test
    @DisplayName("Toggle status multiple times should persist the latest value")
    void testToggleStatusMultipleTimes() {
        Assignment assignment = new Assignment(
            "Homework 5",
            0,
            "2026-02-16T09:00:00",
            "2026-02-20T23:59:00",
            "2026-02-22T23:59:00",
            false,
            series,
            course,
            10
        );

        assertFalse(assignment.isDone());

        assignment.setDoneStatus(true);
        assertTrue(assignment.isDone());

        assignment.setDoneStatus(false);
        assertFalse(assignment.isDone());

        assignment.setDoneStatus(true);
        assertTrue(assignment.isDone());
    }


    // ========================================
    // 2. DATABASE PERSISTENCE TESTS
    // ========================================

    @Test
    @DisplayName("Assignment created as not done should be stored correctly in database")
    void testDatabaseStoresNotDoneStatus() {
        Assignment assignment = new Assignment(
            "Lab 1",
            0,
            "2026-02-16T09:00:00",
            "2026-02-20T23:59:00",
            "2026-02-22T23:59:00",
            false,
            series,
            course,
            10
        );

        model.addAssignment(assignment, series.getId(), course.getId());

        List<Assignment> assignments = model.getAssignments();
        assertEquals(1, assignments.size());
        assertFalse(assignments.get(0).isDone());
    }

    @Test
    @DisplayName("Assignment created as done should be stored correctly in database")
    void testDatabaseStoresDoneStatus() {
        Assignment assignment = new Assignment(
            "Lab 2",
            0,
            "2026-02-16T09:00:00",
            "2026-02-20T23:59:00",
            "2026-02-22T23:59:00",
            true,
            series,
            course,
            10
        );

        model.addAssignment(assignment, series.getId(), course.getId());

        List<Assignment> assignments = model.getAssignments();
        assertEquals(1, assignments.size());
        assertTrue(assignments.get(0).isDone());
    }

    @Test
    @DisplayName("Update status from false to true should persist in database")
    void testUpdateStatusFromFalseToTruePersists() {
        Assignment assignment = new Assignment(
            "Quiz 1",
            0,
            "2026-02-16T09:00:00",
            "2026-02-18T23:59:00",
            null,
            false,
            series,
            course,
            10
        );

        model.addAssignment(assignment, series.getId(), course.getId());

        List<Assignment> assignments = model.getAssignments();
        Assignment persistedAssignment = assignments.get(0);
        assertFalse(persistedAssignment.isDone());

        model.setAssignmentDoneStatus(persistedAssignment, true);

        assignments = model.getAssignments();
        assertTrue(assignments.get(0).isDone());
    }

    @Test
    @DisplayName("Update status from true to false should persist in database")
    void testUpdateStatusFromTrueToFalsePersists() {
        Assignment assignment = new Assignment(
            "Quiz 2",
            0,
            "2026-02-16T09:00:00",
            "2026-02-18T23:59:00",
            null,
            true,
            series,
            course,
            10
        );

        model.addAssignment(assignment, series.getId(), course.getId());

        List<Assignment> assignments = model.getAssignments();
        Assignment persistedAssignment = assignments.get(0);
        assertTrue(persistedAssignment.isDone());

        model.setAssignmentDoneStatus(persistedAssignment, false);

        assignments = model.getAssignments();
        assertFalse(assignments.get(0).isDone());
    }

    @Test
    @DisplayName("Multiple assignments with different statuses should be stored correctly")
    void testMultipleAssignmentsWithDifferentStatuses() {
        Assignment done1 = new Assignment(
            "Midterm Review",
            0,
            "2026-02-01T00:00:00",
            "2026-02-15T23:59:00",
            null,
            true,
            series,
            course,
            10
        );

        Assignment done2 = new Assignment(
            "Lab 3",
            0,
            "2026-02-10T09:00:00",
            "2026-02-14T17:00:00",
            null,
            true,
            series,
            course,
            10
        );

        Assignment notDone = new Assignment(
            "Final Project",
            0,
            "2026-02-16T00:00:00",
            "2026-03-15T23:59:00",
            null,
            false,
            series,
            course,
            10
        );

        model.addAssignment(done1, series.getId(), course.getId());
        model.addAssignment(done2, series.getId(), course.getId());
        model.addAssignment(notDone, series.getId(), course.getId());

        List<Assignment> assignments = model.getAssignments();
        assertEquals(3, assignments.size());

        long doneCount = assignments.stream().filter(Assignment::isDone).count();
        long notDoneCount = assignments.stream().filter(a -> !a.isDone()).count();

        assertEquals(2, doneCount);
        assertEquals(1, notDoneCount);
    }

    @Test
    @DisplayName("Update one assignment status should not affect other assignments")
    void testUpdateOneAssignmentDoesNotAffectOthers() {
        Assignment assignment1 = new Assignment(
            "HW 1",
            0,
            "2026-02-16T09:00:00",
            "2026-02-20T23:59:00",
            null,
            false,
            series,
            course,
            10
        );

        Assignment assignment2 = new Assignment(
            "HW 2",
            0,
            "2026-02-17T09:00:00",
            "2026-02-21T23:59:00",
            null,
            true,
            series,
            course,
            10
        );

        Assignment assignment3 = new Assignment(
            "HW 3",
            0,
            "2026-02-18T09:00:00",
            "2026-02-22T23:59:00",
            null,
            false,
            series,
            course,
            10
        );

        model.addAssignment(assignment1, series.getId(), course.getId());
        model.addAssignment(assignment2, series.getId(), course.getId());
        model.addAssignment(assignment3, series.getId(), course.getId());

        List<Assignment> assignments = model.getAssignments();
        Assignment toUpdate = assignments.get(0); // First assignment

        model.setAssignmentDoneStatus(toUpdate, true);

        assignments = model.getAssignments();
        assertEquals(3, assignments.size());

        long doneCount = assignments.stream().filter(Assignment::isDone).count();
        assertEquals(2, doneCount); // Originally 1 was done, now 2 are done
    }

    // ========================================
    // 3. MODEL INTEGRATION TESTS
    // ========================================

    @Test
    @DisplayName("Model.setAssignmentDoneStatus should update in-memory object and database")
    void testModelSetAssignmentDoneStatusUpdatesEverything() {
        Assignment assignment = new Assignment(
            "Project: MS 1",
            0,
            "2026-02-16T00:00:00",
            "2026-03-01T23:59:00",
            "2026-03-05T23:59:00",
            false,
            series,
            course,
            10
        );

        model.addAssignment(assignment, series.getId(), course.getId());

        List<Assignment> assignments = model.getAssignments();
        Assignment persistedAssignment = assignments.get(0);

        assertFalse(persistedAssignment.isDone());

        model.setAssignmentDoneStatus(persistedAssignment, true);

        assertTrue(persistedAssignment.isDone());

        assignments = model.getAssignments();
        assertTrue(assignments.get(0).isDone());
    }

    @Test
    @DisplayName("Assignment in series should reflect done status change")
    void testAssignmentInSeriesReflectsDoneStatus() {
        Assignment assignment = new Assignment(
            "PA 1",
            0,
            "2026-02-16T09:00:00",
            "2026-02-20T23:59:00",
            null,
            false,
            series,
            course,
            10
        );

        model.addAssignment(assignment, series.getId(), course.getId());

        List<Assignment> assignments = model.getAssignments();
        Assignment persistedAssignment = assignments.get(0);

        model.setAssignmentDoneStatus(persistedAssignment, true);

        // Get series from model and check its assignments
        List<Series> seriesList = model.getSeries();
        Series retrievedSeries = seriesList.get(0);
        List<Assignment> seriesAssignments = retrievedSeries.getAssignments();

        assertEquals(1, seriesAssignments.size());
        assertTrue(seriesAssignments.get(0).isDone());
    }

    @Test
    @DisplayName("Assignment in course should reflect done status change")
    void testAssignmentInCourseReflectsDoneStatus() {
        Assignment assignment = new Assignment(
            "Exam 1",
            0,
            "2026-02-16T10:00:00",
            "2026-02-16T12:00:00",
            null,
            false,
            null,
            course,
            10
        );

        model.addAssignment(assignment, null, course.getId());

        List<Assignment> assignments = model.getAssignments();
        Assignment persistedAssignment = assignments.get(0);

        model.setAssignmentDoneStatus(persistedAssignment, true);

        List<Course> courses = model.getCourses();
        Course retrievedCourse = courses.get(0);
        List<Assignment> courseAssignments = retrievedCourse.getAssignments();

        assertTrue(courseAssignments.stream().anyMatch(Assignment::isDone));
    }

    // ========================================
    // 4. EDGE CASES AND MISC TESTS
    // ========================================

    @Disabled
    @Test
    @DisplayName("Done status should persist after deleting other assignments")
    void testDoneStatusPersistsAfterDeletingOtherAssignments() {
        Assignment done = new Assignment(
            "Keep This Done",
            0,
            "2026-02-16T09:00:00",
            "2026-02-20T23:59:00",
            null,
            true,
            series,
            course,
            10
        );

        Assignment toDelete = new Assignment(
            "Delete This",
            0,
            "2026-02-17T09:00:00",
            "2026-02-21T23:59:00",
            null,
            false,
            series,
            course,
            10
        );

        model.addAssignment(done, series.getId(), course.getId());
        model.addAssignment(toDelete, series.getId(), course.getId());

        List<Assignment> assignments = model.getAssignments();
        Assignment toDeletePersisted = assignments.stream()
            .filter(a -> a.getName().equals("Delete This"))
            .findFirst()
            .orElse(null);

        assertNotNull(toDeletePersisted);

        // model.deleteAssignment(toDeletePersisted);

        assignments = model.getAssignments();
        assertEquals(1, assignments.size());
        assertEquals("Keep This Done", assignments.get(0).getName());
        assertTrue(assignments.get(0).isDone());
    }

    @Test
    @DisplayName("Assignment without series should support done status")
    void testAssignmentWithoutSeriesSupportsStatus() {
        Assignment assignment = new Assignment(
            "Standalone Assignment",
            0,
            "2026-02-16T09:00:00",
            "2026-02-20T23:59:00",
            null,
            false,
            null,  // Standalone Assignment
            course,
            10
        );

        model.addAssignment(assignment, null, course.getId());

        List<Assignment> assignments = model.getAssignments();
        Assignment persistedAssignment = assignments.get(0);

        assertFalse(persistedAssignment.isDone());

        model.setAssignmentDoneStatus(persistedAssignment, true);

        assignments = model.getAssignments();
        assertTrue(assignments.get(0).isDone());
    }

    @Test
    @DisplayName("Assignment with null late date should support done status")
    void testAssignmentWithNullLateDateSupportsStatus() {
        Assignment assignment = new Assignment(
            "No Late Date",
            0,
            "2026-02-16T09:00:00",
            "2026-02-20T23:59:00",
            null,  // No late date
            false,
            series,
            course,
            10
        );

        model.addAssignment(assignment, series.getId(), course.getId());

        List<Assignment> assignments = model.getAssignments();
        Assignment persistedAssignment = assignments.get(0);

        model.setAssignmentDoneStatus(persistedAssignment, true);

        assignments = model.getAssignments();
        assertTrue(assignments.get(0).isDone());
        assertNull(assignments.get(0).getLateDate());
    }

    @Test
    @DisplayName("Toggle status multiple times with database persistence")
    void testToggleStatusMultipleTimesWithDatabase() {
        Assignment assignment = new Assignment(
            "Toggle Test",
            0,
            "2026-02-16T09:00:00",
            "2026-02-20T23:59:00",
            null,
            false,
            series,
            course,
            10
        );

        model.addAssignment(assignment, series.getId(), course.getId());

        List<Assignment> assignments = model.getAssignments();
        Assignment persistedAssignment = assignments.get(0);

        model.setAssignmentDoneStatus(persistedAssignment, true);
        assignments = model.getAssignments();
        assertTrue(assignments.get(0).isDone());

        model.setAssignmentDoneStatus(persistedAssignment, false);
        assignments = model.getAssignments();
        assertFalse(assignments.get(0).isDone());

        model.setAssignmentDoneStatus(persistedAssignment, true);
        assignments = model.getAssignments();
        assertTrue(assignments.get(0).isDone());

        model.setAssignmentDoneStatus(persistedAssignment, false);
        assignments = model.getAssignments();
        assertFalse(assignments.get(0).isDone());
    }
}
