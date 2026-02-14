package edu.ucsd.studentclock.datasource;

import edu.ucsd.studentclock.model.*;

import java.util.List;

public interface IDataSource {
    public List<Course> getCourses();
    public Course getCourseById(int id);
    public void addCourse(Course course);
    public void deleteCourse(int id);
    public List<Series> getSeries();
    public Series getSeriesById(int id);
    public void addSeries(Series series, int courseId);
    public void deleteSeries(int id);
    public List<Assignment> getAssignments();
    public Assignment getAssignmentById(int id);
    public void addAssignment(Assignment a, Integer seriesId, int courseId);
    public void deleteAssignment(int id);
    public int getWeeklyHours();
    public void setWeeklyHours(int hours);
}
