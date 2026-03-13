package edu.ucsd.studentclock.datasource;

import edu.ucsd.studentclock.model.Course;
import edu.ucsd.studentclock.model.Series;
import edu.ucsd.studentclock.model.Assignment;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CourseSQLDAO implements ICourseDAO {
    private static final String url = "jdbc:sqlite:studentclock.db?foreign_keys=on";

    private ISeriesDAO seriesDAO;
    private ITimeEntryDAO timeEntryDAO;

    public CourseSQLDAO() {
        this.seriesDAO = null;
        this.timeEntryDAO = null;
    }

    public void setSeriesDAO(ISeriesDAO seriesDAO) {
        this.seriesDAO = seriesDAO;
    }

    public void setTimeEntryDAO(ITimeEntryDAO timeEntryDAO) {
        this.timeEntryDAO = timeEntryDAO;
    }

    public List<Course> getCourses() {
        String query = "SELECT * FROM courses;";
        List<Course> courses = new ArrayList<>();

        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {
            while (resultSet.next()) {
                String name = resultSet.getString("name");
                int id = resultSet.getInt("id");

                Course course = new Course(name, id);
                course.setSeries(getSeriesByCourse(course, connection));
                course.setAssignments(getAssignmentsByCourse(course, connection));

                courses.add(course);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return courses;
    }
    
    public Course getCourseById(int id) {
        try (Connection connection = DriverManager.getConnection(url)) {
            return getCourseById(id, connection);
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    private Course getCourseById(int id, Connection connection) throws SQLException {
        String query = "SELECT * FROM courses WHERE id = ?;";

        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, id);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    String name = resultSet.getString("name");

                    Course course = new Course(name, id);
                    course.setSeries(getSeriesByCourse(course, connection));
                    course.setAssignments(getAssignmentsByCourse(course, connection));

                    return course;
                }
            }
        }

        return null;
    }

    public Course getShallowCourseById(int id, Connection connection) throws SQLException {
        String query = "SELECT * FROM courses WHERE id = ?;";

        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, id);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return new Course(resultSet.getString("name"), id);
                }
            }
        }

        return null;
    }

    private List<Series> getSeriesByCourse(Course course, Connection connection) throws SQLException {
        String query = "SELECT * FROM series WHERE course_id = ?;";
        List<Series> seriesList = new ArrayList<>();

        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, course.getId());

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    String name = resultSet.getString("name");
                    int id = resultSet.getInt("id");
                    int late_date = resultSet.getInt("late_days");

                    Series series = new Series(name, id, course, late_date);
                    series.setAssignments(seriesDAO.getAssignmentsBySeriesId(series, course, connection));

                    seriesList.add(series);
                }
            }
        }

        return seriesList;
    }

    private List<Assignment> getAssignmentsByCourse(Course course, Connection connection) throws SQLException {
        String query = "SELECT * FROM assignments WHERE course_id = ?;";
        List<Assignment> assignmentsList = new ArrayList<>();

        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, course.getId());

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    String name = resultSet.getString("name");
                    int id = resultSet.getInt("id");
                    String startDate = resultSet.getString("start_date");
                    String endDate = resultSet.getString("end_date");
                    String lateDate = resultSet.getString("late_date");
                    boolean isDone = resultSet.getInt("is_done") == 1;
                    int estimatedHours = resultSet.getInt("estimated_hours"); 
                    int seriesId = resultSet.getInt("series_id");

                    Series series = seriesDAO.getSeriesById(seriesId);

                    Assignment assignment = new Assignment(name, id, startDate, endDate, lateDate, isDone, series, course, estimatedHours);
                    // Load total minutes worked from time_entries table
                    double totalMinutes = timeEntryDAO.getTotalMinutesWorked(id, connection);
                    assignment.addMinutes(totalMinutes);

                    assignmentsList.add(assignment);
                }
            }
        }

        return assignmentsList;
    }

    public int addCourse(Course course) {
        String query = "INSERT INTO courses(name) VALUES(?);";

        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, course.getName());
            
            int affectedRows = preparedStatement.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1);
                    }
                }
            }
        } catch(SQLException e) {
            e.printStackTrace();
        }

        return -1;
    }

    public void clearData() {
        String deleteCourses = "DELETE FROM courses;";
        String resetSequences = "DELETE FROM sqlite_sequence;";

        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement()) {
            statement.execute(deleteCourses);
            statement.execute(resetSequences);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
