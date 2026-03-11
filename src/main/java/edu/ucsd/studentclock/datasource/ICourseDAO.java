package edu.ucsd.studentclock.datasource;

import edu.ucsd.studentclock.model.Course;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface ICourseDAO {
    public void setSeriesDAO(ISeriesDAO seriesDAO);
    public void setTimeEntryDAO(ITimeEntryDAO timeEntryDAO);
    public List<Course> getCourses();
    public Course getCourseById(int id);
    public Course getShallowCourseById(int id, Connection connection) throws SQLException;
    public int addCourse(Course course);
    public void clearData();
}
