package edu.ucsd.studentclock.model;

import java.time.LocalDateTime;
import java.util.List;

public interface IChartService {
    public List<ChartPoint> getChartPoints();
    public List<ChartPoint> getExpChartPoints();
    public int getExpWorkHours();
    public LocalDateTime getBDStartDate();
    public LocalDateTime getBDEndDate();
    public List<TimeEntry> getTimeEntries();
}
