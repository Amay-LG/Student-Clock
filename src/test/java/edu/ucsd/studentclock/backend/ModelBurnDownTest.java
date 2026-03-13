package edu.ucsd.studentclock.backend;

import edu.ucsd.studentclock.model.*;
import edu.ucsd.studentclock.repository.Repository;
import edu.ucsd.studentclock.datasource.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.Time;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

public class ModelBurnDownTest {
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
        
    }

    // ==========================================
    // 1. getExpWorkHours tests
    // ==========================================

    @Test
    @DisplayName("getExpWorkHours should return 0 if no assignments in our big picture timeframe")
    void testExpHoursNoAssignInTimeframe() {
        course = new Course("cse110");
        model.addCourse(course);

        assignment = new Assignment(
            "Homework 1", 0,
            "2026-02-16T09:00:00", 
            "2026-02-20T23:59:00", // End date is in the past
            null, false, null, course, 10
        );

        assertEquals(0.0, model.getExpWorkHours());
    }

    @Test
    @DisplayName("getExpWorkHours should return 0 if we haven't added any assignments")
    void testExpHoursNoAssign() {
        assertEquals(0.0, model.getExpWorkHours());
    }

    @Test
    @DisplayName("getExpWorkHours should return nonzero if we have clocked in")
    void testExpHoursNonzero() {
        course = new Course("cse110");
        model.addCourse(course);

        assignment = new Assignment(
            "Homework 1", 0,
            "2026-02-16T09:00:00", 
            "2028-05-20T23:59:00", // End date is after the end of this quarter
            null, false, null, course, 10
        );

        Assignment assign2 = new Assignment(
            "Homework 2", 0,
            "2026-02-11T09:00:00", 
            "2028-05-20T23:59:00", // End date is after the end of this quarter
            null, false, null, course, 15
        );

        model.addAssignment(assignment, null, course.getId());
        model.addAssignment(assign2, null, course.getId());

        assertEquals(25.0, model.getExpWorkHours());
    }

    @Test
    @DisplayName("getExpWorkHours should accumulate expected work hours for all courses")
    void testExpHoursMultipleCourses() {
        course = new Course("cse110");
        model.addCourse(course);

        Course course2 = new Course("cse11");
        model.addCourse(course2);

        assignment = new Assignment(
            "Homework 1", 0,
            "2026-02-16T09:00:00", 
            "2028-05-20T23:59:00", // End date is after the end of this quarter
            null, false, null, course, 10
        );

        Assignment assign2 = new Assignment(
            "Homework 2", 0,
            "2026-02-11T09:00:00", 
            "2028-05-20T23:59:00", // End date is after the end of this quarter
            null, false, null, course2, 5
        );

        model.addAssignment(assignment, null, course.getId());
        model.addAssignment(assign2, null, course2.getId());

        assertEquals(15, model.getExpWorkHours());
    }

    // ==========================================
    // 2. getBDStartDate tests
    // ==========================================
    @Test
    @DisplayName("getBDStartDate should return null if there's no courses")
    void testStartDateNoCourses() {
        assertEquals(null, model.getBDStartDate());
        course = new Course("cse110");
        model.addCourse(course);
        assertEquals(null, model.getBDStartDate());
    }

    @Test
    @DisplayName("getBDStartDate should return null if no assignments in big picture timeframe")
    void testStartDateNotInRange() {
        course = new Course("cse110");
        model.addCourse(course);

        // Assignment is too early
        assignment = new Assignment(
            "Homework 1", 0,
            "2026-02-16T09:00:00", 
            "2026-02-19T23:59:00", // End date is after the end of this quarter
            null, false, null, course, 10
        );

        // Assignment is too late
        Assignment assignment2 = new Assignment(
            "Homework 1", 0,
            "2027-02-16T09:00:00", 
            "2027-02-19T23:59:00", // End date is after the end of this quarter
            null, false, null, course, 10
        );

        model.addAssignment(assignment, null, course.getId());
        model.addAssignment(assignment2, null, course.getId());

        assertEquals(null, model.getBDStartDate());
    }

    @Test
    @DisplayName("getBDStartDate should return the earliest start date of all assignments falling in big picture timeframe")
    void testStartDateInRange() {
        course = new Course("cse110");
        model.addCourse(course);

        assignment = new Assignment(
            "Homework 1", 0,
            "2026-02-16T09:00:00", 
            "2027-02-19T23:59:00", // End date is after the end of this quarter
            null, false, null, course, 10
        );

        Assignment assign2 = new Assignment(
            "Homework 2", 0,
            "2026-01-16T09:00:00", 
            "2027-02-19T23:59:00", // End date is after the end of this quarter
            null, false, null, course, 10
        );

        model.addAssignment(assignment, null, course.getId());
        model.addAssignment(assign2, null, course.getId());

        LocalDateTime start = LocalDateTime.ofInstant(Instant.parse(assign2.getStartDate() + "Z"), ZoneId.of("Z"));
        assertEquals(start, model.getBDStartDate());
    }

    @Test
    @DisplayName("getBDStartDate should return earliest start date for all courses")
    void testStartDateMultipleCourses() {
        course = new Course("cse110");
        model.addCourse(course);

        Course course2 = new Course("cse11");
        model.addCourse(course2);

        assignment = new Assignment(
            "Homework 1", 0,
            "2026-02-16T09:00:00", 
            "2027-02-19T23:59:00", // End date is after the end of this quarter
            null, false, null, course, 10
        );

        Assignment assign2 = new Assignment(
            "Homework 2", 0,
            "2026-01-16T09:00:00", 
            "2027-02-19T23:59:00", // End date is after the end of this quarter
            null, false, null, course2, 10
        );

        model.addAssignment(assignment, null, course.getId());
        model.addAssignment(assign2, null, course2.getId());

        LocalDateTime start = LocalDateTime.ofInstant(Instant.parse(assign2.getStartDate() + "Z"), ZoneId.of("Z"));
        assertEquals(start, model.getBDStartDate());
    }

    // ==========================================
    // 3. getBDStartDate tests
    // ==========================================
    @Test
    @DisplayName("getBDEndDate should return null if there's no courses")
    void testEndDateNoCourses() {
        assertEquals(null, model.getBDEndDate());
        course = new Course("cse110");
        model.addCourse(course);
        assertEquals(null, model.getBDEndDate());
    }

    @Test
    @DisplayName("getBDEndDate should return null if no assignments in big picture timeframe")
    void testEndDateNotInRange() {
        course = new Course("cse110");
        model.addCourse(course);

        // Assignment is too early
        assignment = new Assignment(
            "Homework 1", 0,
            "2026-02-16T09:00:00", 
            "2026-02-19T23:59:00", // End date is after the end of this quarter
            null, false, null, course, 10
        );

        // Assignment is too late
        Assignment assignment2 = new Assignment(
            "Homework 1", 0,
            "2027-02-16T09:00:00", 
            "2027-02-19T23:59:00", // End date is after the end of this quarter
            null, false, null, course, 10
        );

        model.addAssignment(assignment, null, course.getId());
        model.addAssignment(assignment2, null, course.getId());

        assertEquals(null, model.getBDEndDate());
    }

    @Test
    @DisplayName("getBDEndDate should return the last end date of all assignments falling in big picture timeframe")
    void testEndDateInRange() {
        course = new Course("cse110");
        model.addCourse(course);

        assignment = new Assignment(
            "Homework 1", 0,
            "2026-02-16T09:00:00", 
            "2027-02-19T23:59:00", // End date is after the end of this quarter
            null, false, null, course, 10
        );

        Assignment assign2 = new Assignment(
            "Homework 2", 0,
            "2026-01-16T09:00:00", 
            "2027-02-20T23:59:00", // End date is after the end of this quarter
            null, false, null, course, 10
        );

        model.addAssignment(assignment, null, course.getId());
        model.addAssignment(assign2, null, course.getId());

        LocalDateTime start = LocalDateTime.ofInstant(Instant.parse(assign2.getEndDate() + "Z"), ZoneId.of("Z"));
        assertEquals(start, model.getBDEndDate());
    }

    @Test
    @DisplayName("getBDEndDate should return latest end date for all courses")
    void testEndDateMultipleCourses() {
        course = new Course("cse110");
        model.addCourse(course);

        Course course2 = new Course("cse11");
        model.addCourse(course2);

        assignment = new Assignment(
            "Homework 1", 0,
            "2026-02-16T09:00:00", 
            "2027-02-19T23:59:00", // End date is after the end of this quarter
            null, false, null, course, 10
        );

        Assignment assign2 = new Assignment(
            "Homework 2", 0,
            "2026-01-16T09:00:00", 
            "2027-02-20T23:59:00", // End date is after the end of this quarter
            null, false, null, course2, 10
        );

        model.addAssignment(assignment, null, course.getId());
        model.addAssignment(assign2, null, course2.getId());

        LocalDateTime start = LocalDateTime.ofInstant(Instant.parse(assign2.getEndDate() + "Z"), ZoneId.of("Z"));
        assertEquals(start, model.getBDEndDate());
    }

    // ==========================================
    // 3. getChartPoints tests
    // ==========================================
    @Test
    @DisplayName("getChartPoints should return null if there's no assignments")
    void testChartPointsNoCourses() {
        assertEquals(null, model.getChartPoints());
        course = new Course("cse110");
        model.addCourse(course);
        assertEquals(null, model.getChartPoints());
    }

    @Test
    @DisplayName("getChartPoints should return null if no assignments in big picture timeframe")
    void testChartPointNotInRange() { 
        course = new Course("cse110");
        model.addCourse(course);

        // Assignment is too early
        assignment = new Assignment(
            "Homework 1", 0,
            "2026-02-16T09:00:00", 
            "2026-02-19T23:59:00", // End date is after the end of this quarter
            null, false, null, course, 10
        );

        // Assignment is too late
        Assignment assignment2 = new Assignment(
            "Homework 1", 0,
            "2027-02-16T09:00:00", 
            "2027-02-19T23:59:00", // End date is after the end of this quarter
            null, false, null, course, 10
        );

        model.addAssignment(assignment, null, course.getId());
        model.addAssignment(assignment2, null, course.getId());

        assertEquals(null, model.getChartPoints());
    }

    @Test
    @DisplayName("getChartPoints should return a list of all points in range")
    void testChartPointsInRange() {
        course = new Course("cse110");
        model.addCourse(course);

        assignment = new Assignment(
            "Homework 1", 0,
            "2026-02-16T09:00:00", 
            "2027-02-19T23:59:00", // End date is after the end of this quarter
            null, false, null, course, 10
        );

        Assignment assign2 = new Assignment(
            "Homework 2", 0,
            "2026-01-16T09:00:00", 
            "2027-02-20T23:59:00", // End date is after the end of this quarter
            null, false, null, course, 10
        );

        model.addAssignment(assignment, null, course.getId());
        model.addAssignment(assign2, null, course.getId());

        TimeEntry te = new TimeEntry(
            0, assign2, 45, 
            "2026-01-17T09:00:00", 1, 
            "2026-01-17T09:00:00", "2026-01-17T09:45:00"
        );

        assertEquals(0, model.getTimeEntries().size());

        model.addTimeEntry(te);

        assertEquals(1, model.getTimeEntries().size());
        
        ChartPoint first = new ChartPoint(
            LocalDateTime.ofInstant(parseDate(assign2.getStartDate()), ZoneId.of("Z")).with(LocalTime.MIN), 
            20.0, 
            0, 
            true
        );
        ChartPoint second = new ChartPoint(
            LocalDateTime.ofInstant(parseDate("2026-01-17T00:00:00"), ZoneId.of("Z")), 
            20.0, 
            assign2.getCourse().getId(), 
            true
        );
        ChartPoint third = new ChartPoint(
            LocalDateTime.ofInstant(parseDate("2026-01-18T00:00:00"), ZoneId.of("Z")), 
            19.25, 
            assign2.getCourse().getId(), 
            false
        );
        // Last point should correspond with current day
        ChartPoint fourth = new ChartPoint(
            LocalDateTime.now(ZoneId.of("Z")).with(LocalTime.MIN), 
            19.25, 
            0, 
            false
        );

        // assertEquals(0, fourth.getDate());

        ChartPoint[] expCp = {first, second, third, fourth};
        List<ChartPoint> actualCp = model.getChartPoints();

        assertEquals(4, actualCp.size());
        assertEquals(1, model.getTimeEntries().size());

        // Check hours
        assertEquals(expCp[0].getHours(), actualCp.get(0).getHours());
        assertEquals(expCp[1].getHours(), actualCp.get(1).getHours());
        assertEquals(expCp[2].getHours(), actualCp.get(2).getHours());
        assertEquals(expCp[3].getHours(), actualCp.get(3).getHours());


        // Check x axis (dates)
        assertEquals(expCp[0].getDate(), actualCp.get(0).getDate());
        assertEquals(expCp[1].getDate(), actualCp.get(1).getDate());
        assertEquals(expCp[2].getDate(), actualCp.get(2).getDate());
        assertEquals(expCp[3].getDate(), actualCp.get(3).getDate());
    }

    @Test
    @DisplayName("getChartPoints should return a list of all points in range")
    void testChartPointsInRange2() {
        course = new Course("cse110");
        model.addCourse(course);

        assignment = new Assignment(
            "Homework 1", 0,
            "2026-02-16T09:00:00", 
            "2027-02-19T23:59:00", // End date is after the end of this quarter
            null, false, null, course, 10
        );

        Assignment assign2 = new Assignment(
            "Homework 2", 0,
            "2026-01-16T09:00:00", 
            "2027-02-20T23:59:00", // End date is after the end of this quarter
            null, false, null, course, 10
        );

        model.addAssignment(assignment, null, course.getId());
        model.addAssignment(assign2, null, course.getId());

        TimeEntry te = new TimeEntry(
            0, assign2, 45, 
            "2026-01-17T09:00:00", 1, 
            "2026-01-17T09:00:00", "2026-01-17T09:45:00"
        );

        TimeEntry te2 = new TimeEntry(
            1, assignment, 135, 
            "2026-02-16T11:00:00", 1, 
            "2026-02-16T11:00:00", "2026-02-16T13:15:00"
        );

        assertEquals(0, model.getTimeEntries().size());

        model.addTimeEntry(te);
        model.addTimeEntry(te2);

        assertEquals(2, model.getTimeEntries().size());
        
        ChartPoint first = new ChartPoint(
            LocalDateTime.ofInstant(parseDate(assign2.getStartDate()), ZoneId.of("Z")).with(LocalTime.MIN), 
            20.0, 
            0, 
            true
        );
        ChartPoint second = new ChartPoint(
            LocalDateTime.ofInstant(parseDate("2026-01-17T00:00:00"), ZoneId.of("Z")), 
            20.0, 
            assign2.getCourse().getId(), 
            true
        );
        ChartPoint third = new ChartPoint(
            LocalDateTime.ofInstant(parseDate("2026-01-18T00:00:00"), ZoneId.of("Z")), 
            19.25, 
            assign2.getCourse().getId(), 
            false
        );
        ChartPoint fourth = new ChartPoint(
            LocalDateTime.ofInstant(parseDate("2026-02-16T00:00:00"), ZoneId.of("Z")), 
            19.25, 
            assign2.getCourse().getId(), 
            true
        );
        ChartPoint fifth = new ChartPoint(
            LocalDateTime.ofInstant(parseDate("2026-02-17T00:00:00"), ZoneId.of("Z")), 
            17.0, 
            assign2.getCourse().getId(), 
            false
        );
        ChartPoint sixth = new ChartPoint(
            LocalDateTime.now(ZoneId.of("Z")).with(LocalTime.MIN), 
            17.0, 
            0, 
            false
        );
        ChartPoint[] expCp = {first, second, third, fourth, fifth, sixth};
        List<ChartPoint> actualCp = model.getChartPoints();

        assertEquals(6, actualCp.size());
        assertEquals(2, model.getTimeEntries().size());

        // Check hours
        assertEquals(expCp[0].getHours(), actualCp.get(0).getHours());
        assertEquals(expCp[1].getHours(), actualCp.get(1).getHours());
        assertEquals(expCp[2].getHours(), actualCp.get(2).getHours());
        assertEquals(expCp[3].getHours(), actualCp.get(3).getHours());
        assertEquals(expCp[4].getHours(), actualCp.get(4).getHours());
        assertEquals(expCp[5].getHours(), actualCp.get(5).getHours());

        // Check x axis (dates)
        assertEquals(expCp[0].getDate(), actualCp.get(0).getDate());
        assertEquals(expCp[1].getDate(), actualCp.get(1).getDate());
        assertEquals(expCp[2].getDate(), actualCp.get(2).getDate());
        assertEquals(expCp[3].getDate(), actualCp.get(3).getDate());
        assertEquals(expCp[4].getDate(), actualCp.get(4).getDate());
        assertEquals(expCp[5].getDate(), actualCp.get(5).getDate());

        // Check start value
        assertEquals(expCp[0].getStart(), actualCp.get(0).getStart());
        assertEquals(expCp[1].getStart(), actualCp.get(1).getStart());
        assertEquals(expCp[2].getStart(), actualCp.get(2).getStart());
        assertEquals(expCp[3].getStart(), actualCp.get(3).getStart());
        assertEquals(expCp[4].getStart(), actualCp.get(4).getStart());
        assertEquals(expCp[5].getStart(), actualCp.get(5).getStart());

        // Check id value
        assertEquals(expCp[0].getCourseId(), actualCp.get(0).getCourseId());
        assertEquals(expCp[1].getCourseId(), actualCp.get(1).getCourseId());
        assertEquals(expCp[2].getCourseId(), actualCp.get(2).getCourseId());
        assertEquals(expCp[3].getCourseId(), actualCp.get(3).getCourseId());
        assertEquals(expCp[4].getCourseId(), actualCp.get(4).getCourseId());
        assertEquals(expCp[5].getCourseId(), actualCp.get(5).getCourseId());
    }

    @Test
    @DisplayName("getChartPoints should handle overlapping lines")
    void testChartPointsInRange3() {
        course = new Course("cse110");
        model.addCourse(course);

        assignment = new Assignment(
            "Homework 1", 0,
            "2026-02-16T09:00:00", 
            "2027-02-19T23:59:00", // End date is after the end of this quarter
            null, false, null, course, 10
        );

        Assignment assign2 = new Assignment(
            "Homework 2", 0,
            "2026-01-16T09:00:00", 
            "2027-02-20T23:59:00", // End date is after the end of this quarter
            null, false, null, course, 10
        );

        model.addAssignment(assignment, null, course.getId());
        model.addAssignment(assign2, null, course.getId());

        TimeEntry te = new TimeEntry(
            0, assign2, 45, 
            "2026-02-17T09:00:00", 1, 
            "2026-02-17T09:00:00", "2026-02-17T09:45:00"
        );

        TimeEntry te2 = new TimeEntry(
            1, assignment, 135, 
            "2026-02-17T11:00:00", 1, 
            "2026-02-17T11:00:00", "2026-02-17T13:15:00"
        );

        assertEquals(0, model.getTimeEntries().size());

        model.addTimeEntry(te);
        model.addTimeEntry(te2);

        assertEquals(2, model.getTimeEntries().size());
        
        ChartPoint first = new ChartPoint(
            LocalDateTime.ofInstant(parseDate(assign2.getStartDate()), ZoneId.of("Z")).with(LocalTime.MIN), 
            20.0, 
            0, 
            true
        );
        ChartPoint second = new ChartPoint(
            LocalDateTime.ofInstant(parseDate("2026-02-17T00:00:00"), ZoneId.of("Z")), 
            20.0, 
            assign2.getCourse().getId(), 
            true
        );
        ChartPoint third = new ChartPoint(
            LocalDateTime.ofInstant(parseDate("2026-02-17T00:00:00"), ZoneId.of("Z")), 
            20.0, 
            assign2.getCourse().getId(), 
            true
        );
        ChartPoint fourth = new ChartPoint(
            LocalDateTime.ofInstant(parseDate("2026-02-18T00:00:00"), ZoneId.of("Z")), 
            17.0, 
            assign2.getCourse().getId(), 
            false
        );
        ChartPoint fifth = new ChartPoint(
            LocalDateTime.ofInstant(parseDate("2026-02-18T00:00:00"), ZoneId.of("Z")), 
            17.0, 
            assign2.getCourse().getId(), 
            false
        );
        ChartPoint sixth = new ChartPoint(
            LocalDateTime.now(ZoneId.of("Z")).with(LocalTime.MIN), 
            17.0, 
            0, 
            false
        );
        ChartPoint[] expCp = {first, second, third, fourth, fifth, sixth};
        List<ChartPoint> actualCp = model.getChartPoints();

        assertEquals(6, actualCp.size());
        assertEquals(2, model.getTimeEntries().size());

        // Check hours
        assertEquals(expCp[0].getHours(), actualCp.get(0).getHours());
        assertEquals(expCp[1].getHours(), actualCp.get(1).getHours());
        assertEquals(expCp[2].getHours(), actualCp.get(2).getHours());
        assertEquals(expCp[3].getHours(), actualCp.get(3).getHours());
        assertEquals(expCp[4].getHours(), actualCp.get(4).getHours());
        assertEquals(expCp[5].getHours(), actualCp.get(5).getHours());

        // Check x axis (dates)
        assertEquals(expCp[0].getDate(), actualCp.get(0).getDate());
        assertEquals(expCp[1].getDate(), actualCp.get(1).getDate());
        assertEquals(expCp[2].getDate(), actualCp.get(2).getDate());
        assertEquals(expCp[3].getDate(), actualCp.get(3).getDate());
        assertEquals(expCp[4].getDate(), actualCp.get(4).getDate());
        assertEquals(expCp[5].getDate(), actualCp.get(5).getDate());

        // Check start value
        assertEquals(expCp[0].getStart(), actualCp.get(0).getStart());
        assertEquals(expCp[1].getStart(), actualCp.get(1).getStart());
        assertEquals(expCp[2].getStart(), actualCp.get(2).getStart());
        assertEquals(expCp[3].getStart(), actualCp.get(3).getStart());
        assertEquals(expCp[4].getStart(), actualCp.get(4).getStart());
        assertEquals(expCp[5].getStart(), actualCp.get(5).getStart());

        // Check id value
        assertEquals(expCp[0].getCourseId(), actualCp.get(0).getCourseId());
        assertEquals(expCp[1].getCourseId(), actualCp.get(1).getCourseId());
        assertEquals(expCp[2].getCourseId(), actualCp.get(2).getCourseId());
        assertEquals(expCp[3].getCourseId(), actualCp.get(3).getCourseId());
        assertEquals(expCp[4].getCourseId(), actualCp.get(4).getCourseId());
        assertEquals(expCp[5].getCourseId(), actualCp.get(5).getCourseId());
    }

    @Test
    @DisplayName("BD Flat line: no time entry")
    void testChartPointsMockTimeNoTE() {
        course = new Course("cse110");
        model.addCourse(course);

        String mockTimeStr = "2026-02-25T09:00:00Z";
        ZoneId pst = ZoneId.of("America/Los_Angeles");
        LocalDateTime localDt = LocalDateTime.parse(mockTimeStr.substring(0, mockTimeStr.length() - 1));
        model.setClock(Clock.fixed(localDt.atZone(pst).toInstant(), pst));

        assignment = new Assignment(
            "HW", 0,
            "2026-02-22T09:00:00", 
            "2026-02-28T23:59:00", // End date is after the end of this quarter
            null, false, null, course, 10
        );

        model.addAssignment(assignment, null, course.getId());

        ChartPoint first = new ChartPoint(
            LocalDateTime.ofInstant(parseDate(assignment.getStartDate()), ZoneId.of("Z")).with(LocalTime.MIN), 
            10.0, 
            0, 
            true
        );
        ChartPoint second = new ChartPoint(
            LocalDateTime.ofInstant(parseDate("2026-02-25T00:00:00"), ZoneId.of("Z")), 
            10.0, 
            0, 
            true
        );

        assertEquals(2, model.getChartPoints().size());
        assertEquals(first.getDate(), model.getChartPoints().get(0).getDate());
        assertEquals(second.getDate(), model.getChartPoints().get(1).getDate());
    }

    @Test
    @DisplayName("BD Flat line: time entry with gap day")
    void testChartPointsMockTime() {
        course = new Course("cse110");
        model.addCourse(course);

        String mockTimeStr = "2026-02-25T09:00:00Z";
        ZoneId pst = ZoneId.of("America/Los_Angeles");
        LocalDateTime localDt = LocalDateTime.parse(mockTimeStr.substring(0, mockTimeStr.length() - 1));
        model.setClock(Clock.fixed(localDt.atZone(pst).toInstant(), pst));

        // model.setMockTime("2026-02-25T09:00:00");

        assignment = new Assignment(
            "HW", 0,
            "2026-02-22T09:00:00", 
            "2026-02-28T23:59:00", // End date is after the end of this quarter
            null, false, null, course, 10
        );

        TimeEntry te = new TimeEntry(
            1, assignment, 120, 
            "2026-02-23T11:00:00", 1, 
            "2026-02-23T11:00:00", "2026-02-23T13:00:00"
        );

        model.addAssignment(assignment, null, course.getId());
        model.addTimeEntry(te);

        ChartPoint first = new ChartPoint(
            LocalDateTime.ofInstant(parseDate("2026-02-22T00:00:00"), ZoneId.of("Z")).with(LocalTime.MIN), 
            10.0, 
            0, 
            true
        );
        ChartPoint second = new ChartPoint(
            LocalDateTime.ofInstant(parseDate("2026-02-23T00:00:00"), ZoneId.of("Z")), 
            10.0, 
            0, 
            true
        );
        ChartPoint third = new ChartPoint(
            LocalDateTime.ofInstant(parseDate("2026-02-24T00:00:00"), ZoneId.of("Z")), 
            8.0, 
            0, 
            true
        );
        ChartPoint fourth = new ChartPoint(
            LocalDateTime.ofInstant(parseDate("2026-02-25T00:00:00"), ZoneId.of("Z")), 
            8.0, 
            0, 
            true
        );

        assertEquals(4, model.getChartPoints().size());
        assertEquals(first.getDate(), model.getChartPoints().get(0).getDate());
        assertEquals(second.getDate(), model.getChartPoints().get(1).getDate());
        assertEquals(third.getDate(), model.getChartPoints().get(2).getDate());
        assertEquals(fourth.getDate(), model.getChartPoints().get(3).getDate());

        assertEquals(first.getHours(), model.getChartPoints().get(0).getHours());
        assertEquals(second.getHours(), model.getChartPoints().get(1).getHours());
        assertEquals(third.getHours(), model.getChartPoints().get(2).getHours());
        assertEquals(fourth.getHours(), model.getChartPoints().get(3).getHours());
    }

    // Copied from model
    private Instant parseDate(String date) {
        if (!date.endsWith("Z")) date = date + "Z";
        return Instant.parse(date);
    }
}