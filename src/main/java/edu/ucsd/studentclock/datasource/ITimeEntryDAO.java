package edu.ucsd.studentclock.datasource;

import edu.ucsd.studentclock.model.TimeEntry;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface ITimeEntryDAO {
    public void setAssignmentDAO(IAssignmentDAO assignmentDAO);
    public double getTotalAssignmentTime();
    public List<TimeEntry> getTotalTimeEntries();
    public List<TimeEntry> getTimeEntriesByAssignment(int assignmentId);
    public double getTotalMinutesWorked(int assignmentId, Connection connection) throws SQLException;
    public int addTimeEntry(TimeEntry timeEntry);
    public void clearData();
}
