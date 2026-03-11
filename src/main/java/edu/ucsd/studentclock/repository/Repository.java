package edu.ucsd.studentclock.repository;

import edu.ucsd.studentclock.datasource.ICourseDAO;
import edu.ucsd.studentclock.datasource.ISeriesDAO;
import edu.ucsd.studentclock.datasource.IAssignmentDAO;
import edu.ucsd.studentclock.datasource.IWeeklyStudyHoursDAO;
import edu.ucsd.studentclock.datasource.ITimeEntryDAO;
import edu.ucsd.studentclock.model.Course;
import edu.ucsd.studentclock.model.Series;
import edu.ucsd.studentclock.model.Assignment;
import edu.ucsd.studentclock.model.TimeEntry;
import java.util.List;

public class Repository {
    private ICourseDAO courseDAO;
    private ISeriesDAO seriesDAO;
    private IAssignmentDAO assignmentDAO;
    private IWeeklyStudyHoursDAO weeklyStudyHoursDAO;
    private ITimeEntryDAO timeEntryDAO;

    public Repository(ICourseDAO courseDAO, ISeriesDAO seriesDAO, IAssignmentDAO assignmentDAO, IWeeklyStudyHoursDAO weeklyStudyHoursDAO, ITimeEntryDAO timeEntryDAO) {
        this.courseDAO = courseDAO;
        this.seriesDAO = seriesDAO;
        this.assignmentDAO = assignmentDAO;
        this.weeklyStudyHoursDAO = weeklyStudyHoursDAO;
        this.timeEntryDAO = timeEntryDAO;
    }

    public List<Course> getCourses() {
        return courseDAO.getCourses();
    }

    public Course getCourseById(int id) {
        return courseDAO.getCourseById(id);
    }

    public int addCourse(Course course) {
        return courseDAO.addCourse(course);
    }

    public List<Series> getSeries() {
        return seriesDAO.getSeries();
    }

    public int addSeries(Series series, int courseId) {
        return seriesDAO.addSeries(series, courseId);
    }

    public List<Assignment> getAssignments() {
        return assignmentDAO.getAssignments();
    }
    
    public Assignment getAssignmentById(int assignId) {
        return assignmentDAO.getAssignmentById(assignId);
    }
    
    public int addAssignment(Assignment assignment, Integer seriesId, int courseId) {
        return assignmentDAO.addAssignment(assignment, seriesId, courseId);
    }

    public void updateAssignmentDoneStatus(int id, boolean isDone) {
        assignmentDAO.updateAssignmentDoneStatus(id, isDone);
    }

    public void addWeeklyHours() {
        weeklyStudyHoursDAO.addWeeklyHours();
    }

    public int getWeeklyHours() {
        return weeklyStudyHoursDAO.getWeeklyHours();
    }

    public void setWeeklyHours(int hours) {
        weeklyStudyHoursDAO.setWeeklyHours(hours);
    }

    public double getTotalAssignmentTime() {
        return timeEntryDAO.getTotalAssignmentTime();
    }

    public List<TimeEntry> getTotalTimeEntries() {
        return timeEntryDAO.getTotalTimeEntries();
    }

    public List<TimeEntry> getTimeEntriesByAssignment(int assignmentId) {
        return timeEntryDAO.getTimeEntriesByAssignment(assignmentId);
    }

    public int addTimeEntry(TimeEntry entry) {
        return timeEntryDAO.addTimeEntry(entry);
    }

    public void clearData() {
        assignmentDAO.clearData();
        seriesDAO.clearData();
        courseDAO.clearData();
        weeklyStudyHoursDAO.clearData();
        timeEntryDAO.clearData();
    }
}
