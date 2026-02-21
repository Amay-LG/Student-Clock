package edu.ucsd.studentclock.repository;


import edu.ucsd.studentclock.datasource.IDataSource;
import edu.ucsd.studentclock.model.Assignment;
import edu.ucsd.studentclock.model.Course;
import edu.ucsd.studentclock.model.Series;
import java.util.List;
import edu.ucsd.studentclock.model.TimeEntry;

public class Repository {
    private IDataSource dataSource;
    public Repository(IDataSource dataSource) {

        this.dataSource = dataSource;
    }

    public int addCourse(Course course) {
        return dataSource.addCourse(course);
    }

    public double getTotalAssignmentTime() {
        return dataSource.getTotalAssignmentTime();
    }

    public List<Course> getCourses() {
        return dataSource.getCourses();
    }


    public void deleteAssignment(int assignId) {
        dataSource.deleteAssignment(assignId);
    }

    public Course getCourseById(int id) {
        return dataSource.getCourseById(id);
    }

    public void deleteCourse(int courseId) {
        dataSource.deleteCourse(courseId);
    }

    public int addSeries(Series series, int courseId) {
        return dataSource.addSeries(series, courseId);
    }

    public List<Series> getSeries() {
        return dataSource.getSeries();
    }    

    public void deleteSeries(int seriesId) {
        dataSource.deleteSeries(seriesId);
    }

    public int getWeeklyHours() {
        return dataSource.getWeeklyHours();
    }

    public void setWeeklyHours(int hours) {
        dataSource.setWeeklyHours(hours);
    }

    public int addAssignment(Assignment assignment, Integer seriesId, int courseId) {
        return dataSource.addAssignment(assignment, seriesId, courseId);
    }

    public List<Assignment> getAssignments() {
        return dataSource.getAssignments();
    }

    public void updateAssignmentDoneStatus(int id, boolean isDone) {
        dataSource.updateAssignmentDoneStatus(id, isDone);
    }


    public void clearData() {
        dataSource.clearDatabase();
    }

    public int addTimeEntry(TimeEntry entry) {
        return dataSource.addTimeEntry(entry);
    }

    public List<TimeEntry> getTimeEntriesByAssignment(int assignmentId) {
        return dataSource.getTimeEntriesByAssignment(assignmentId);
    }


    public Assignment getAssignmentById(int assignId) {
        return dataSource.getAssignmentById(assignId);
    }

    public List<TimeEntry> getTotalTimeEntries() {
        return dataSource.getTotalTimeEntries();
    }
}
