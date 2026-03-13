package edu.ucsd.studentclock.model;

import java.util.List;

public interface IPriorityService {
    public double getPriorityPercent(Assignment assignment);
    public double getPriority(Assignment assignment);
    public List<Assignment> getBDAssignments();
}
