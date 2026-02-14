package edu.ucsd.studentclock.repository;

import java.util.List;

import edu.ucsd.studentclock.datasource.IDataSource;
import edu.ucsd.studentclock.datasource.SQLDataSource;
import edu.ucsd.studentclock.model.Assignment;
import edu.ucsd.studentclock.model.Course;
import edu.ucsd.studentclock.model.Series;


// every method is delegated to the SQLDataSource object
public class Repository {
    private IDataSource dataSource;
    public Repository(IDataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void addCourse(Course course) {
        dataSource.addCourse(course);
    }

    public List<Course> getCourses() {
        return dataSource.getCourses();
    }

    public void addAssignment(Assignment assignment, Integer seriesId, int courseId) {
        dataSource.addAssignment(assignment, seriesId, courseId);
    }

    public void deleteAssignment(int assignId) {
        dataSource.deleteAssignment(assignId);
    }

    public Course getCourseById(int id) {
      return dataSource.getCourseById(id);
    }

    public void addSeries(Series series, int courseId) {
        dataSource.addSeries(series, courseId);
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
}

