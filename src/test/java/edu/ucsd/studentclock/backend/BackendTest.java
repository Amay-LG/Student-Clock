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

import java.util.ArrayList;

public class BackendTest {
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
    private Series series;

    @BeforeEach
    void setup() {
        course = new Course("CSE 140", 0);
        assignment = new Assignment("Midterm", 0, "2026-02-16T09:00:00", "2026-02-20T23:59:00", "2026-02-22T23:59:00", false, null, course, 10);
        series = new Series("Quiz", 0, course, 0);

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

    @Test
    @DisplayName("Test Assignment Functionality")
    void testInitandGetAssignment(){
        assertEquals(assignment.getCourse(), course);
        assertEquals(assignment.getId(), 0);
        assertEquals(assignment.getStartDate(), "2026-02-16T09:00:00");
        assertEquals(assignment.getEndDate(), "2026-02-20T23:59:00");
        assertEquals(assignment.getLateDate(), "2026-02-22T23:59:00");
        assertFalse(assignment.isDone());
        assertNull(assignment.getSeries());
    }

    @Test
    @DisplayName("Test Course Functionality")
    void testInitandGetCourse(){
        assertEquals(course.getName(), "CSE 140");
        assertEquals(course.getId(), 0);
        assertEquals(course.getSeries(), new ArrayList<Series>());
        ArrayList<Assignment> assignmentList = new ArrayList<Assignment>();
        assertEquals(course.getAssignments(), assignmentList);
        assignmentList.add(assignment);
        course.addAssignment(assignment);
        assertEquals(course.getAssignments(), assignmentList);
    }

    @Test
    @DisplayName("Test Series functionality")
    void seriesTest(){
        Assignment ass2 = new Assignment("HW", 0, "2026-02-15T09:00:00", "2026-02-17T23:59:00", "2026-02-19T23:59:00", false, series, course, 10);
        ArrayList<Assignment> list = new ArrayList<Assignment>();

        assertEquals(series.getName(), "Quiz");
        assertEquals(series.getId(), 0);
        assertEquals(series.getCourse(), course);
        assertEquals(series.getAssignments(), list);

        series.addAssignment(ass2);
        list.add(ass2);

        assertEquals(series.getAssignments(), list);
    }

    @Test
    @DisplayName("Database/Repository should be initialized as empty before anything is added")
    void modelEmptyTest(){
        ArrayList<Assignment> listA = new ArrayList<Assignment>();
        ArrayList<Series> listS = new ArrayList<Series>();
        ArrayList<Course> listC = new ArrayList<Course>();

        assertEquals(model.getAssignments(), listA);
        assertEquals(model.getSeries(), listS); 
        assertEquals(model.getCourses(), listC);
    }

    @Test
    @DisplayName("Test Database/Repository")
    void modelRepoDataSourceTest() {
        ArrayList<Assignment> listA = new ArrayList<Assignment>();
        ArrayList<Series> listS = new ArrayList<Series>();
        ArrayList<Course> listC = new ArrayList<Course>();

        Course course1 = new Course("CSE 110", 0);
        Course course2 = new Course("CSE 112", 0); 

        Series series1 = new Series("PA", 0, course1, 0);
        Series series2 = new Series("PB", 0, course1, 0);
        Series series3 = new Series("PC", 0, course2, 0);
        Series series4 = new Series("PD", 0, course2, 0);

        Assignment as1 = new Assignment("PA1", 0, "2026-02-16T09:00:00", "2026-02-20T23:59:00", "2026-02-22T23:59:00", false, series1, course1, 10);
        Assignment as2 = new Assignment("PA2", 0, "2026-02-16T09:00:00", "2026-02-20T23:59:00", "2026-02-22T23:59:00", false, series1, course1, 10);
        Assignment as3 = new Assignment("PB1", 0, "2026-02-16T09:00:00", "2026-02-23T23:59:00", "2026-02-25T23:59:00", false, series2, course1, 10);
        Assignment as4 = new Assignment("PB2", 0, "2026-02-16T09:00:00", "2026-02-23T23:59:00", "2026-02-25T23:59:00", false, series2, course1, 10);
        Assignment as5 = new Assignment("PC1", 0, "2026-02-16T09:00:00", "2026-02-26T23:59:00", "2026-02-28T23:59:00", false, series3, course2, 10);
        Assignment as6 = new Assignment("PC2", 0, "2026-02-16T09:00:00", "2026-02-26T23:59:00", "2026-02-28T23:59:00", false, series3, course2, 10);
        Assignment as7 = new Assignment("PD1", 0, "2026-02-16T09:00:00", "2026-03-01T23:59:00", "2026-03-03T23:59:00", false, series4, course2, 10);
        Assignment as8 = new Assignment("PD2", 0, "2026-02-16T09:00:00", "2026-03-01T23:59:00", "2026-03-03T23:59:00", false, series4, course2, 10);


        series1.addAssignment(as1); series1.addAssignment(as2); series2.addAssignment(as3); series2.addAssignment(as4);
        series3.addAssignment(as5); series3.addAssignment(as6); series4.addAssignment(as7); series4.addAssignment(as8);

        course1.addSeries(series1); course1.addSeries(series2);
        course2.addSeries(series3); course2.addSeries(series4);

        model.addCourse(course1);
        model.addCourse(course2);
        listC.add(course1);
        listC.add(course2);

        model.addSeries(series1, course1);
        model.addSeries(series2, course1);
        model.addSeries(series3, course2);
        model.addSeries(series4, course2);
        listS.add(series1);
        listS.add(series2);
        listS.add(series3);
        listS.add(series4);

        model.addAssignment(as1, series1.getId(), course1.getId());
        model.addAssignment(as2, series1.getId(), course1.getId());
        model.addAssignment(as3, series2.getId(), course1.getId());
        model.addAssignment(as4, series2.getId(), course1.getId());
        model.addAssignment(as5, series3.getId(), course2.getId());
        model.addAssignment(as6, series3.getId(), course2.getId());
        model.addAssignment(as7, series4.getId(), course2.getId());
        model.addAssignment(as8, series4.getId(), course2.getId());
        listA.add(as1);
        listA.add(as2);
        listA.add(as3);
        listA.add(as4);
        listA.add(as5);
        listA.add(as6);
        listA.add(as7);
        listA.add(as8);
        
        assertEquals(model.getAssignments().size(), listA.size());
        assertEquals(model.getAssignments().toString(), listA.toString());
        assertEquals(model.getCourses().size(), listC.size());
        assertEquals(model.getCourses().toString(), listC.toString());
        assertEquals(model.getSeries().size(), listS.size());
        assertEquals(model.getSeries().toString(), listS.toString());

        model.setAssignmentDoneStatus(as1, true);
        assertTrue(as1.isDone());
        assertTrue(series1.getAssignments().get(0).isDone());

        /*
        model.deleteAssignment(as8);
        series4.getAssignments().remove(as8);
        course2.getAssignments().remove(as8);
        listA.remove(as8);

        assertEquals(model.getAssignments().size(), listA.size());
        assertEquals(model.getAssignments().toString(), listA.toString());
        assertEquals(model.getCourses().size(), listC.size());
        assertEquals(model.getCourses().toString(), listC.toString());
        assertEquals(model.getSeries().size(), listS.size());
        assertEquals(model.getSeries().toString(), listS.toString());

        model.deleteSeries(series3);
        course2.getSeries().remove(series3);
        listS.remove(series3);
        listA.remove(as5);
        listA.remove(as6);
        course2.getAssignments().remove(as5);
        course2.getAssignments().remove(as6);
        assertEquals(model.getAssignments().size(), listA.size());

        assertEquals(model.getAssignments().size(), listA.size());
        assertEquals(model.getAssignments().toString(), listA.toString());
        assertEquals(model.getCourses().size(), listC.size());
        assertEquals(model.getCourses().toString(), listC.toString());
        assertEquals(model.getSeries().size(), listS.size());
        assertEquals(model.getSeries().toString(), listS.toString());

        model.deleteCourse(course2);
        listC.remove(course2);
        listA.remove(as7);
        listS.remove(series4);

        assertEquals(model.getAssignments().size(), listA.size());
        assertEquals(model.getAssignments().toString(), listA.toString());
        assertEquals(model.getCourses().size(), listC.size());
        assertEquals(model.getCourses().toString(), listC.toString());
        assertEquals(model.getSeries().size(), listS.size());
        assertEquals(model.getSeries().toString(), listS.toString());
        */
    }

    

    @Disabled("placeholder date strings need to be replaced with ISO-8601 format")
    @Test
    @DisplayName("Test Time Entries and Total Assignment Time")
    void totalTimeEntriesTest() {

        // create course 
        Course course1 = new Course("CSE 110", 0);
        model.addCourse(course1);

        //create assignment
        Assignment as1 = new Assignment("PA1", 0, "monday", "friday", "saturday", false, null, course1,10);

        model.addAssignment(as1, null, course1.getId());

        //create time entries
        //60 minutes
        TimeEntry t1 = new TimeEntry(0, as1, 60.0, "monday",1,"monday","monday");

        //40 minutes
        TimeEntry t2 = new TimeEntry(0, as1,40.0, "friday",1, "friday", "friday");

        //add time entries
        model.addTimeEntry(t1);
        model.addTimeEntry(t2);

        //get entries from database
        ArrayList<TimeEntry> entries = new ArrayList<>(model.getTimeEntriesByAssignment(as1.getId()));

        //should have 2 entries
        assertEquals(2, entries.size());

        // total should be 90 minutes
        double total = model.getTotalAssignmentTime();
        assertEquals(100.0, total);
        
    }

    @Disabled("placeholder date strings need to be replaced with ISO-8601 format")
    @Test
    @DisplayName("Test getTotalTimeEntries returns all entries")
    void getAllTimeEntriesTest() {

        Course c = new Course("CSE 101", 0);
        model.addCourse(c);

        Assignment a = new Assignment("HW1", 0, "start", "end", "late", false, null, c, 10);
        model.addAssignment(a, null, c.getId());

        TimeEntry t1 = new TimeEntry(0, a, 30.0, "today", 1, "s", "e");
        TimeEntry t2 = new TimeEntry(0, a, 45.0, "today", 1, "s", "e");

        model.addTimeEntry(t1);
        model.addTimeEntry(t2);

        ArrayList<TimeEntry> allEntries = new ArrayList<>(model.getTotalTimeEntries());

        assertEquals(2, allEntries.size());
    }

    @Disabled("placeholder date strings need to be replaced with ISO-8601 format")
    @Test
    @DisplayName("Total time across multiple assignments")
    void multipleAssignmentTotalTimeTest() {

        Course c = new Course("CSE 110", 0);
        model.addCourse(c);

        Assignment a1 = new Assignment("A1", 0, "s", "e", "l", false, null, c, 10);
        Assignment a2 = new Assignment("A2", 0, "s", "e", "l", false, null, c, 10);

        model.addAssignment(a1, null, c.getId());
        model.addAssignment(a2, null, c.getId());

        model.addTimeEntry(new TimeEntry(0, a1, 60.0, "d", 1, "s", "e"));
        model.addTimeEntry(new TimeEntry(0, a2, 40.0, "d", 1, "s", "e"));

        double total = model.getTotalAssignmentTime();

        assertEquals(100.0, total);
    }

    @Disabled
    @Test
    @DisplayName("Deleting assignment removes its time entries")
    void deleteAssignmentRemovesTimeEntriesTest() {

        Course c = new Course("CSE 140", 0);
        model.addCourse(c);

        Assignment a = new Assignment("Project", 0, "s", "e", "l", false, null, c, 10);
        model.addAssignment(a, null, c.getId());

        model.addTimeEntry(new TimeEntry(0, a, 20.0, "d", 1, "s", "e"));
        model.addTimeEntry(new TimeEntry(0, a, 30.0, "d", 1, "s", "e"));

        // model.deleteAssignment(a);

        ArrayList<TimeEntry> entries = new ArrayList<>(model.getTotalTimeEntries());

        assertEquals(0, entries.size());
    }
}