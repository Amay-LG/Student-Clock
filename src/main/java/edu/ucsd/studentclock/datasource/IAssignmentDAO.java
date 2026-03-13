package edu.ucsd.studentclock.datasource;

import edu.ucsd.studentclock.model.Assignment;
import java.util.List;

public interface IAssignmentDAO {
    public void setCourseDAO(ICourseDAO courseDAO);
    public void setSeriesDAO(ISeriesDAO seriesDAO);
    public void setTimeEntryDAO(ITimeEntryDAO timeEntryDAO);
    public List<Assignment> getAssignments();
    public Assignment getAssignmentById(int id);
    public int addAssignment(Assignment assignment, Integer seriesId, int courseId);
    public void updateAssignmentDoneStatus(int id, boolean isDone);
    public void clearData();
}
