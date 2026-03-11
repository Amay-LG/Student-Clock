package edu.ucsd.studentclock.backend;

import edu.ucsd.studentclock.model.*;
import edu.ucsd.studentclock.repository.Repository;
import edu.ucsd.studentclock.datasource.SQLDataSource;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.List;

// NOTE: Tests marked with (*) assume today is 2026-02-20.
// The in-progress date range is 2026-02-10 to 2026-03-02 (10 days elapsed, 20 total).

public class OverallStudyStatusTest {
    private Course course;
    private Series series;
    private SQLDataSource dataSource;
    private Repository repo;
    private Model model;

    //mock date
    private static final String TODAY = "2026-02-20T00:00:00";

    //start/end hour    
    private static final String TIME_START = "2026-02-02T00:00:00";
    private static final String TIME_END = "2026-02-02T00:05:00";

    //start/end hour    
    private static final String TIME_START2 = "2026-02-03T00:00:00";
    private static final String TIME_END2 = "2026-02-03T00:05:00";

    // Assignment in progress: started 10 days ago, due 10 days from now (as of 2026-02-20)
    private static final String START_IN_PROGRESS = "2026-02-10T00:00:00";
    private static final String END_IN_PROGRESS   = "2026-03-02T00:00:00";

    private static final String START_IN_PROGRESS2 = "2026-02-10T00:00:00";
    private static final String END_IN_PROGRESS2   = "2026-03-22T00:00:00";

    // Assignment not started: start date in the future
    private static final String START_FUTURE = "2026-02-24T00:00:00";
    private static final String END_FUTURE   = "2026-03-04T00:00:00";

    // Assignment past due: both start and end in the past
    private static final String START_PAST_DUE = "2026-02-07T00:00:00";
    private static final String END_PAST_DUE   = "2026-02-13T00:00:00";

    @BeforeEach
    void setup() {
        dataSource = new SQLDataSource();
        repo = new Repository(dataSource);
        model = new Model(repo);

        model.clearData();

        course = new Course("CSE 110", 0);
        model.addCourse(course);

        model.setMockTime(TODAY);
        model.setWeeklyHours(0);
    }

    @AfterEach
    void done() {
        model.setCurrTime();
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

    //Model Tests

    @Test
    @DisplayName("Overall Study Status for One Assignment with no hours should be 100% behind")
    void testStudyStatusOneAssignment() {
        Assignment a = makeAssignment(START_IN_PROGRESS, END_IN_PROGRESS, null, 10);
        assertEquals("100% behind", model.getStudyStatus());
    }

    @Test
    @DisplayName("Overall Study Status for One Assignment with no hours should be 100% behind")
    void testStudyStatusOneAssignmentStart() {
        Assignment a = makeAssignment(TODAY, END_IN_PROGRESS, null, 10);
        //assertEquals(0, model.getTotalDailyHrsNeeded());
        assertEquals("100% behind", model.getStudyStatus());
    }

    @Test
    @DisplayName("Overall Study Status for One Assignment with the right hours should be on track")
    void testStudyStatusOneAssignmentProgress() {
        Assignment a = makeAssignment(START_IN_PROGRESS, END_IN_PROGRESS, null, 10);
        assertEquals("100% behind", model.getStudyStatus());
        model.addTimeEntry(new TimeEntry(0, a, 330, START_IN_PROGRESS, 1, TIME_START, TIME_END));
        assertEquals("On track", model.getStudyStatus());
    }

    @Test
    @DisplayName("Time Entries should be cumulative")
    void testStudyStatusTwoTimeEntries() {
        Assignment a = makeAssignment(START_IN_PROGRESS, END_IN_PROGRESS, null, 10);
        assertEquals("100% behind", model.getStudyStatus());
        model.addTimeEntry(new TimeEntry(0, a, 165, START_IN_PROGRESS, 1, TIME_START, TIME_END));
        model.addTimeEntry(new TimeEntry(0, a, 165, START_IN_PROGRESS, 1, TIME_START2, TIME_END2));
        assertEquals("On track", model.getStudyStatus());
    }
    @Test
    @DisplayName("Assignment percentages should be averaged out")
    void testStudyStatusTwoAssignments() {
        Assignment a = makeAssignment(START_IN_PROGRESS, END_IN_PROGRESS, null, 10);
        Assignment b = makeAssignment(START_IN_PROGRESS, END_IN_PROGRESS, null, 10);
        assertEquals("100% behind", model.getStudyStatus());
        model.addTimeEntry(new TimeEntry(0, a, 165, START_IN_PROGRESS, 1, TIME_START, TIME_END));
        //model.addTimeEntry(new TimeEntry(0, b, 165, START_IN_PROGRESS, 1, TIME_START2, TIME_END2));
        assertEquals("75% behind", model.getStudyStatus());
    }

    @Test
    @DisplayName("Assignment percentages should be averaged out")
    void testStudyStatusTwoAssignmentsPosNeg() {
        Assignment a = makeAssignment(START_IN_PROGRESS, END_IN_PROGRESS, null, 10);
        Assignment b = makeAssignment(START_IN_PROGRESS, END_IN_PROGRESS, null, 10);
        assertEquals("100% behind", model.getStudyStatus());
        model.addTimeEntry(new TimeEntry(0, a, 330+165, START_IN_PROGRESS, 1, TIME_START, TIME_END));
        model.addTimeEntry(new TimeEntry(0, b, 165, START_IN_PROGRESS, 1, TIME_START2, TIME_END2));
        assertEquals("On track", model.getStudyStatus());
    }

    @Test
    //@Disabled
    @DisplayName("Assignment percentages should be averaged out correctly")
    void testStudyStatusTwoAssignmentsDifferentWeight() {
        Assignment a = makeAssignment(START_IN_PROGRESS, END_IN_PROGRESS, null, 10);
        Assignment b = makeAssignment(START_IN_PROGRESS, END_IN_PROGRESS2, null, 10);
        assertEquals("100% behind", model.getStudyStatus());
        model.addTimeEntry(new TimeEntry(0, a, 330+165 , START_IN_PROGRESS, 1, TIME_START, TIME_END));
        model.addTimeEntry(new TimeEntry(0, b, 165, START_IN_PROGRESS2, 1, TIME_START2, TIME_END2));
        assertEquals("33% ahead", model.getStudyStatus());
    }

    @Test
    //@Disabled
    @DisplayName("Assignment percentages should be averaged out correctly")
    void testStudyStatusTwoAssignmentsDifferentWeights() {
        Assignment a = makeAssignment(START_IN_PROGRESS, END_IN_PROGRESS, null, 10);
        Assignment b = makeAssignment(START_IN_PROGRESS2, END_IN_PROGRESS2, null, 10);
        assertEquals("100% behind", model.getStudyStatus());
        model.addTimeEntry(new TimeEntry(0, a, 330, START_IN_PROGRESS, 1, TIME_START, TIME_END));
        model.addTimeEntry(new TimeEntry(0, b, 165, START_IN_PROGRESS2, 1, TIME_START2, TIME_END2));
        assertEquals("On track", model.getStudyStatus());
    }

    @Test
    //@Disabled
    @DisplayName("Assignment percentages should be averaged out correctly")
    void testStudyStatusTwoAssignmentsDifferentWeights2() {
        Assignment a = makeAssignment(START_IN_PROGRESS, END_IN_PROGRESS, null, 10);
        Assignment b = makeAssignment(START_IN_PROGRESS2, END_IN_PROGRESS2, null, 10);
        assertEquals("100% behind", model.getStudyStatus());
        model.addTimeEntry(new TimeEntry(0, a, 330, START_IN_PROGRESS, 1, TIME_START, TIME_END));
        model.addTimeEntry(new TimeEntry(0, b, 0, START_IN_PROGRESS2, 1, TIME_START2, TIME_END2));
        assertEquals("33% behind", model.getStudyStatus());
    }

    @Test
    @DisplayName("Changing weekly study hours should affect how behind you are")
    void testStudyStatusOneWeeklyStudyHours() {
        Assignment a = makeAssignment(START_IN_PROGRESS, END_IN_PROGRESS, null, 10);
        model.addTimeEntry(new TimeEntry(0, a, 330, START_IN_PROGRESS, 1, TIME_START, TIME_END));
        assertEquals("On track", model.getStudyStatus());
        model.setWeeklyHours(10);
        assertEquals("45% behind", model.getStudyStatus());
    }


}