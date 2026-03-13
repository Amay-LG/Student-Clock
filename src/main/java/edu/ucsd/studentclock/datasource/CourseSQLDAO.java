package edu.ucsd.studentclock.datasource;

import edu.ucsd.studentclock.model.Course;
import edu.ucsd.studentclock.model.Series;
import edu.ucsd.studentclock.model.Assignment;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * SQLite-backed data access object for courses.
 */
public class CourseSQLDAO implements ICourseDAO {
    private static final String url = "jdbc:sqlite:studentclock.db?foreign_keys=on";
    private static final Logger LOGGER = Logger.getLogger(CourseSQLDAO.class.getName());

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

    /**
     * Returns all stored courses with their associated series and assignments.
     *
     * @return the stored courses
     */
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
            LOGGER.log(Level.SEVERE, "Failed to load courses.", e);
        }

        return courses;
    }

    /**
     * Returns the course with the given id, or null if none is found.
     *
     * @param id the course id
     * @return the matching course, or null
     */
    public Course getCourseById(int id) {
        try (Connection connection = DriverManager.getConnection(url)) {
            return getCourseById(id, connection);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to load course with id " + id + ".", e);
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
                    int lateDate = resultSet.getInt("late_days");

                    Series series = new Series(name, id, course, lateDate);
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
                    Assignment assignment = new Assignment(
                            name, id, startDate, endDate, lateDate, isDone, series, course, estimatedHours);
                    double totalMinutes = timeEntryDAO.getTotalMinutesWorked(id, connection);
                    assignment.addMinutes(totalMinutes);

                    assignmentsList.add(assignment);
                }
            }
        }

        return assignmentsList;
    }

    /**
     * Persists a course and returns its generated id.
     *
     * @param course the course to store
     * @return the generated id, or -1 on failure
     */
    public int addCourse(Course course) {
        String query = "INSERT INTO courses(name) VALUES(?);";

        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement preparedStatement = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            preparedStatement.setString(1, course.getName());

            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to add course " + course.getName() + ".", e);
        }

        return -1;
    }

    /**
     * Removes all course data and resets SQLite id sequences.
     */
    public void clearData() {
        String deleteCourses = "DELETE FROM courses;";
        String resetSequences = "DELETE FROM sqlite_sequence;";

        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement()) {
            statement.execute(deleteCourses);
            statement.execute(resetSequences);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to clear course data.", e);
        }
    }
}
