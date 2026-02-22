package edu.ucsd.studentclock.datasource;

import edu.ucsd.studentclock.model.*;

import java.util.List;

public interface IDataSource {
    public List<Course> getCourses();
    public Course getCourseById(int id);
    public int addCourse(Course course);
    public boolean deleteCourse(int id);
    public List<Series> getSeries();
    public Series getSeriesById(int id);
    public int addSeries(Series series, int courseId);
    public boolean deleteSeries(int id);
    public List<Assignment> getAssignments();
    public Assignment getAssignmentById(int id);
    public int addAssignment(Assignment a, Integer seriesId, int courseId);
    public boolean deleteAssignment(int id);
    public int getWeeklyHours();
    public void setWeeklyHours(int hours);
    public void updateAssignmentDoneStatus(int id, boolean isDone);
    public void clearDatabase();
    public List<TimeEntry> getTimeEntriesByAssignment(int assignmentId);
    public double getTotalAssignmentTime();
    public int addTimeEntry(TimeEntry entry);
    public double getTotalMinutesByCourse(int courseId);
    public double getTotalMinutesByAssignment(int assignmentId);
    public List<TimeEntry> getTotalTimeEntries();
}
