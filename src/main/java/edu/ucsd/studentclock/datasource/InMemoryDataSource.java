package edu.ucsd.studentclock.datasource;

import edu.ucsd.studentclock.model.*;

import java.util.ArrayList;
import java.util.List;

public class InMemoryDataSource implements IDataSource {
    private List<Course> courses;
    private List<Assignment> assignments;
    private List<Series> series;
    private int weeklyHours;

    public InMemoryDataSource() {
        courses = new ArrayList<>();
        assignments = new ArrayList<>();
        series = new ArrayList<>();
        weeklyHours = 0;
    }

    public List<Course> getCourses() {
        return List.copyOf(courses);
    }

    public Course getCourseById(int id) {
        for (Course c : courses) {
            if (c.getId() == id) {
                return c;
            }
        }
        return null;
    }

    public int addCourse(Course course) {
        courses.add(course);
        return course.getId();
    }

    public boolean deleteCourse(int id) {
        int len = courses.size();
        for (int i = 0; i < len; ++i) {
            if (courses.get(i).getId() == id) {
                courses.remove(i);
                return true;
            }
        }
        return false;
    }

    public List<Series> getSeries() {
        return List.copyOf(series);
    }

    public Series getSeriesById(int id) {
        for (Series s : series) {
            if (s.getId() == id) {
                return s;
            }
        }
        return null;
    }

    public int addSeries(Series series, int courseId) {
        this.series.add(series);
        for (Course c : courses) {
            if (c.getId() == courseId) {
                c.addSeries(series);
                return series.getId();
            }
        }
        return -1;
    }

    public boolean deleteSeries(int id) {
        int nseries = series.size();
        for (int i = 0; i < nseries; ++i) {
            if (series.get(i).getId() == id) {
                series.remove(i);
                return true;
                // We should probably also remove from course.getSeries
            }
        }
        return false;
    }

    public List<Assignment> getAssignments() {
        return List.copyOf(assignments);
    }

    public Assignment getAssignmentById(int id) {
        for (Assignment a : assignments) {
            if (a.getId() == id) {
                return a;
            }
        }
        return null;
    }

    public int addAssignment(Assignment a, Integer seriesId, int courseId) {
        assignments.add(a);
        if (seriesId != null) {
            for (Series s : series) {
                if (s.getId() == seriesId) {
                    // Series.addAssignment not implemented yet
                }
            }
        }
        for (Course c : courses) {
            if (c.getId() == courseId) {
                c.addAssignment(a);
                return a.getId();
            }
        }
        return -1;
    }

    // Could maybe add courseId parameter? unless it's not necessary in sql db
    public boolean deleteAssignment(int id) {
        int nassign = assignments.size();
        for (int i = 0; i < nassign; ++i) {
            if (assignments.get(i).getId() == id) {
                assignments.remove(i);
                return true;
            }
        }
        return false;
    }

    public int getWeeklyHours() {
        return weeklyHours;
    }

    public void setWeeklyHours(int hours) {
        weeklyHours = hours;
    }

    @Override
    public void updateAssignmentDoneStatus(int id, boolean isDone) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'updateAssignmentDoneStatus'");
    }

    @Override
    public void clearDatabase() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'clearDatabase'");
    }

    @Override
    public List<TimeEntry> getTimeEntriesByAssignment(int assignmentId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getTimeEntriesByAssignment'");
    }

    @Override
    public List<TimeEntry> getTotalTimeEntries() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getTotalTimeEntries'");
    }

    @Override
    public double getTotalAssignmentTime() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getTotalAssignmentTime'");
    }


    @Override
    public int addTimeEntry(TimeEntry entry) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'addTimeEntry'");
    }
}
