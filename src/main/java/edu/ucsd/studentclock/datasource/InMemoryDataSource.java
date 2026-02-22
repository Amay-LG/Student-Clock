package edu.ucsd.studentclock.datasource;

import edu.ucsd.studentclock.model.*;

import java.util.ArrayList;
import java.util.List;

public class InMemoryDataSource implements IDataSource {
    private List<Course> courses;
    private List<Assignment> assignments;
    private List<Series> series;
    private List<TimeEntry> timeEntries;
    private int weeklyHours;
    private static int assignIdCnt = 0;
    private static int courseIdCnt = 0;
    private static int seriesIdCnt = 0;

    public InMemoryDataSource() {
        courses = new ArrayList<>();
        assignments = new ArrayList<>();
        series = new ArrayList<>();
        timeEntries = new ArrayList<>();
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
        course.setId(courseIdCnt++);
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
        series.setId(seriesIdCnt++);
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
        a.setId(assignIdCnt++);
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
        for (int i = 0; i < assignments.size(); i++) {
            if (assignments.get(i).getId() == id) {
                assignments.get(i).setDoneStatus(isDone);
            }
        }
    }

    @Override
    public void clearDatabase() {
        assignments.clear();
        series.clear();
        courses.clear();
        timeEntries.clear();
        weeklyHours = 0;
    }

    @Override
    public List<TimeEntry> getTimeEntriesByAssignment(int assignmentId) {
        if (timeEntries != null) {
            List<TimeEntry> te = new ArrayList<>();
            for (TimeEntry t : timeEntries) {
                if (t.getAssignment().getId() == assignmentId) {
                    te.add(t);
                }
            }
            return te;
        }
        return null;
    }

    @Override
    public List<TimeEntry> getTotalTimeEntries() {
        return timeEntries;
    }

    @Override
    public List<TimeEntry> getTotalTimeEntries() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getTotalTimeEntries'");
    }

    @Override
    public double getTotalAssignmentTime() {
        double total = 0;
        if (timeEntries != null) {
            for (TimeEntry t : timeEntries) {
                total += t.getDurationMins();
            }
        }
        return total;
    }


    @Override
    public int addTimeEntry(TimeEntry entry) {
        timeEntries.add(entry);
        return -1; // not sure whawt this is supposed to return
    }

    @Override
    public double getTotalMinutesByCourse(int courseId) {
        if (timeEntries != null) {
            double min = 0;
            for (TimeEntry t : timeEntries) {
                if (t.getAssignment().getCourse().getId() == courseId) {
                    min += t.getDurationMins();
                }
            }
            return min;
        }
        return 0;
    }

    @Override
    public double getTotalMinutesByAssignment(int assignmentId) {
        if (timeEntries != null) {
            double min = 0;
            for (TimeEntry t : timeEntries) {
                if (t.getAssignment().getId() == assignmentId) {
                    min += t.getDurationMins();
                }
            }
            return min;
        }
        return 0;
    }
}
