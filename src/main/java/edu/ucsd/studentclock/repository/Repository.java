package edu.ucsd.studentclock.repository;


import java.util.List;

import edu.ucsd.studentclock.datasource.SQLDataSource;
import edu.ucsd.studentclock.model.Assignment;
import edu.ucsd.studentclock.model.Course;
import edu.ucsd.studentclock.model.Series;
import edu.ucsd.studentclock.model.TimeEntry;


// every method is delegated to the SQLDataSource object
public class Repository {
    private SQLDataSource dataSource;
    public Repository(SQLDataSource dataSource) {
        this.dataSource = dataSource;
    }


    public int addCourse(Course course) {
        return dataSource.addCourse(course);
    }

    public List<Course> getCourses() {
        return dataSource.getCourses();
    }

    public void deleteCourse(int courseId) {
        dataSource.deleteCourse(courseId);
    }

    public int addAssignment(Assignment assignment, Integer seriesId, int courseId) {
        return dataSource.addAssignment(assignment, seriesId, courseId);
    }

    public List<Assignment> getAssignments() {
        return dataSource.getAssignments();
    }

    public void deleteAssignment(int assignId) {
        dataSource.deleteAssignment(assignId);
    }

    public int addSeries(Series series, int courseId) {
        return dataSource.addSeries(series, courseId);
    }

    public List<Series> getSeries() {
        return dataSource.getSeries();

    }

    public Course getCourseById(int id) {
      return dataSource.getCourseById(id);
    }

    

    public void deleteSeries(int seriesId) {
        dataSource.deleteSeries(seriesId);
    }

    public void clearData(){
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
}



