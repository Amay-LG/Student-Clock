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

    public void addCourse(Course course) {
        courses.add(course);
    }

    public void deleteCourse(int id) {
        int len = courses.size();
        for (int i = 0; i < len; ++i) {
            if (courses.get(i).getId() == id) {
                courses.remove(i);
                return;
            }
        }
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

    public void addSeries(Series series, int courseId) {
        this.series.add(series);
        for (Course c : courses) {
            if (c.getId() == courseId) {
                c.addSeries(series);
            }
        }
    }

    public void deleteSeries(int id) {
        int nseries = series.size();
        for (int i = 0; i < nseries; ++i) {
            if (series.get(i).getId() == id) {
                series.remove(i);
                // We should probably also remove from course.getSeries
            }
        }
    }

    public List<Assignment> getAssignments() {
        return List.copyOf(assignments);
    }

    public Assignment getAssignmentById(int id) {
        for (Assignment a : assignments) {
            if (a.getID() == id) {
                return a;
            }
        }
        return null;
    }

    public void addAssignment(Assignment a, Integer seriesId, int courseId) {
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
            }
        }
    }

    // Could maybe add courseId parameter? unless it's not necessary in sql db
    public void deleteAssignment(int id) {
        int nassign = assignments.size();
        for (int i = 0; i < nassign; ++i) {
            if (assignments.get(i).getID() == id) {
                assignments.remove(i);
            }
        }
    }

    public int getWeeklyHours() {
        return weeklyHours;
    }

    public void setWeeklyHours(int hours) {
        weeklyHours = hours;
    }
}
