package edu.ucsd.studentclock.repository;

import edu.ucsd.studentclock.datasource.SQLDataSource;
import edu.ucsd.studentclock.model.Course;
import edu.ucsd.studentclock.model.Series;
import edu.ucsd.studentclock.model.Assignment;
import java.util.List;

public class Repository {
    private SQLDataSource dataSource;

    public Repository(SQLDataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void addCourse(Course course) {
        dataSource.addCourse(course);
    }

    public List<Course> getCourses() {
        return dataSource.getCourses();
    }

    public void deleteCourse(int courseId) {
        dataSource.deleteCourse(courseId);
    }

    public void addAssignment(Assignment assignment, Integer seriesId, int courseId) {
        dataSource.addAssignment(assignment, seriesId, courseId);
    }

    public List<Assignment> getAssignments() {
        return dataSource.getAssignments();
    }

    public void deleteAssignment(int assignId) {
        dataSource.deleteAssignment(assignId);
    }

    public void addSeries(Series series, int courseId) {
        dataSource.addSeries(series, courseId);
    }

    public List<Series> getSeries() {
        return dataSource.getSeries();
    }

    public void deleteSeries(int seriesId) {
        dataSource.deleteSeries(seriesId);
    }
}
