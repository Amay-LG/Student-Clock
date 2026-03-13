package edu.ucsd.studentclock.datasource;

import edu.ucsd.studentclock.model.Assignment;
import edu.ucsd.studentclock.model.Course;
import edu.ucsd.studentclock.model.Series;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * SQLite-backed data access object for series.
 */
public class SeriesSQLDAO implements ISeriesDAO {
    private static final String url = "jdbc:sqlite:studentclock.db?foreign_keys=on";
    private static final Logger LOGGER = Logger.getLogger(SeriesSQLDAO.class.getName());

    private ICourseDAO courseDAO;
    private ITimeEntryDAO timeEntryDAO;

    public SeriesSQLDAO() {
        this.courseDAO = null;
        this.timeEntryDAO = null;
    }

    public void setCourseDAO(ICourseDAO courseDAO) {
        this.courseDAO = courseDAO;
    }

    public void setTimeEntryDAO(ITimeEntryDAO timeEntryDAO) {
        this.timeEntryDAO = timeEntryDAO;
    }

    /**
     * Returns all stored series with their associated assignments.
     *
     * @return the stored series
     */
    public List<Series> getSeries() {
        String query = "SELECT * FROM series;";
        List<Series> seriesList = new ArrayList<>();

        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {
            while (resultSet.next()) {
                String name = resultSet.getString("name");
                int id = resultSet.getInt("id");
                Course course = courseDAO.getShallowCourseById(resultSet.getInt("course_id"), connection);
                int lateDays = resultSet.getInt("late_days");

                Series series = new Series(name, id, course, lateDays);
                series.setAssignments(getAssignmentsBySeriesId(series, course, connection));
                seriesList.add(series);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to load series.", e);
        }

        return seriesList;
    }

    public Series getSeriesById(int id) {
        try (Connection connection = DriverManager.getConnection(url)) {
            return getSeriesById(id, connection);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to load series with id " + id + ".", e);
        }

        return null;
    }

    private Series getSeriesById(int id, Connection connection) throws SQLException {
        String query = "SELECT * FROM series WHERE id = ?;";

        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, id);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    String name = resultSet.getString("name");
                    Course course = courseDAO.getShallowCourseById(resultSet.getInt("course_id"), connection);
                    int lateDays = resultSet.getInt("late_days");

                    Series series = new Series(name, id, course, lateDays);
                    series.setAssignments(getAssignmentsBySeriesId(series, course, connection));
                    return series;
                }
            }
        }

        return null;
    }

    public Series getShallowSeriesById(int id, Connection connection) throws SQLException {
        String query = "SELECT * FROM series WHERE id = ?;";

        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, id);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    String name = resultSet.getString("name");
                    Course course = courseDAO.getShallowCourseById(resultSet.getInt("course_id"), connection);
                    int lateDays = resultSet.getInt("late_days");

                    return new Series(name, id, course, lateDays);
                }
            }
        }

        return null;
    }

    /**
     * Returns all assignments associated with the given series.
     *
     * @param series the parent series
     * @param course the owning course
     * @param connection the active database connection
     * @return the matching assignments
     * @throws SQLException if the query fails
     */
    public List<Assignment> getAssignmentsBySeriesId(Series series, Course course, Connection connection) throws SQLException {
        String query = "SELECT * FROM assignments WHERE series_id = ?;";
        List<Assignment> assignmentsList = new ArrayList<>();

        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, series.getId());

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    String name = resultSet.getString("name");
                    int id = resultSet.getInt("id");
                    String startDate = resultSet.getString("start_date");
                    String endDate = resultSet.getString("end_date");
                    String lateDate = resultSet.getString("late_date");
                    boolean isDone = resultSet.getInt("is_done") == 1;
                    int estimatedHours = resultSet.getInt("estimated_hours");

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
     * Persists a series and returns its generated id.
     *
     * @param series the series to store
     * @param courseId the owning course id
     * @return the generated id, or -1 on failure
     */
    public int addSeries(Series series, int courseId) {
        String query = "INSERT INTO series(name, course_id, late_days) VALUES(?, ?, ?);";

        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement preparedStatement = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            preparedStatement.setString(1, series.getName());
            preparedStatement.setInt(2, courseId);
            preparedStatement.setInt(3, series.getLateDays());

            int affectedRows = preparedStatement.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to add series " + series.getName() + ".", e);
        }

        return -1;
    }

    /**
     * Removes all series data and resets SQLite id sequences.
     */
    public void clearData() {
        String deleteSeries = "DELETE FROM series;";
        String resetSequences = "DELETE FROM sqlite_sequence;";

        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement()) {
            statement.execute(deleteSeries);
            statement.execute(resetSequences);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to clear series data.", e);
        }
    }
}
