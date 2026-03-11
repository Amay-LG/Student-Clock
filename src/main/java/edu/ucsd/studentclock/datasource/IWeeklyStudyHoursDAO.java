package edu.ucsd.studentclock.datasource;

public interface IWeeklyStudyHoursDAO {
    public void addWeeklyHours();
    public int getWeeklyHours();
    public void setWeeklyHours(int hours);
    public void clearData();
}
