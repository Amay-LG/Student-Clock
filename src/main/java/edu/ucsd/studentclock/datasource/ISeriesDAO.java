package edu.ucsd.studentclock.datasource;

import edu.ucsd.studentclock.model.Course;
import edu.ucsd.studentclock.model.Series;
import edu.ucsd.studentclock.model.Assignment;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface ISeriesDAO {
    public void setCourseDAO(ICourseDAO courseDAO);
    public void setTimeEntryDAO(ITimeEntryDAO timeEntryDAO);
    public List<Series> getSeries();
    public Series getSeriesById(int id);
    public Series getShallowSeriesById(int id, Connection connection) throws SQLException;
    public List<Assignment> getAssignmentsBySeriesId(Series series, Course course, Connection connection) throws SQLException;
    public int addSeries(Series series, int courseId);
    public void clearData();
}
