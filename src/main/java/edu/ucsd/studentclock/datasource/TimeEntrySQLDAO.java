package edu.ucsd.studentclock.datasource;

import edu.ucsd.studentclock.model.Assignment;
import edu.ucsd.studentclock.model.TimeEntry;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * SQLite-backed data access object for time entries.
 */
public class TimeEntrySQLDAO implements ITimeEntryDAO {
    private static final String url = "jdbc:sqlite:studentclock.db?foreign_keys=on";
    private static final Logger LOGGER = Logger.getLogger(TimeEntrySQLDAO.class.getName());

    private IAssignmentDAO assignmentDAO;

    public TimeEntrySQLDAO() {
        this.assignmentDAO = null;
    }

    public void setAssignmentDAO(IAssignmentDAO assignmentDAO) {
        this.assignmentDAO = assignmentDAO;
    }

    public double getTotalAssignmentTime() {
        String query = "SELECT duration_mins FROM time_entries;";
        double totalMinutes = 0.0;

        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement preparedStatement = connection.prepareStatement(query);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                totalMinutes += resultSet.getDouble("duration_mins");
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to load total assignment time.", e);
        }

        return totalMinutes;
    }

    public List<TimeEntry> getTotalTimeEntries() {
        String query = "SELECT * FROM time_entries;";
        List<TimeEntry> timeEntries = new ArrayList<>();

        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement preparedStatement = connection.prepareStatement(query);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                int id = resultSet.getInt("id");
                int assignmentId = resultSet.getInt("assignment_id");
                Assignment assignment = assignmentDAO.getAssignmentById(assignmentId);
                double durationMins = resultSet.getDouble("duration_mins");
                String createdAt = resultSet.getString("created_at");
                int isManual = resultSet.getInt("is_manual");
                String startTime = resultSet.getString("start_time");
                String endTime = resultSet.getString("end_time");

                TimeEntry entry = new TimeEntry(
                        id,
                        assignment,
                        durationMins,
                        createdAt,
                        isManual,
                        startTime,
                        endTime
                );

                timeEntries.add(entry);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to load time entries.", e);
        }

        return timeEntries;
    }

    /**
     * Returns all time entries for the given assignment.
     *
     * @param assignmentId the assignment id
     * @return the matching time entries
     */
    public List<TimeEntry> getTimeEntriesByAssignment(int assignmentId) {
        String query = "SELECT * FROM time_entries WHERE assignment_id = ?;";
        List<TimeEntry> timeEntries = new ArrayList<>();

        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, assignmentId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                Assignment assignment = assignmentDAO.getAssignmentById(assignmentId);

                if (assignment == null) {
                    return timeEntries;
                }

                while (resultSet.next()) {
                    int id = resultSet.getInt("id");
                    double durationMins = resultSet.getDouble("duration_mins");
                    String createdAt = resultSet.getString("created_at");
                    int isManual = resultSet.getInt("is_manual");
                    String startTime = resultSet.getString("start_time");
                    String endTime = resultSet.getString("end_time");

                    TimeEntry entry = new TimeEntry(
                            id,
                            assignment,
                            durationMins,
                            createdAt,
                            isManual,
                            startTime,
                            endTime
                    );

                    timeEntries.add(entry);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to load time entries for assignment " + assignmentId + ".", e);
        }

        return timeEntries;
    }

    public double getTotalMinutesWorked(int assignmentId, Connection connection) throws SQLException {
        String query = "SELECT SUM(duration_mins) FROM time_entries WHERE assignment_id = ?;";

        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, assignmentId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    double total = resultSet.getDouble(1);
                    return resultSet.wasNull() ? 0.0 : total;
                }
            }
        }

        return 0.0;
    }

    /**
     * Persists a time entry and returns its generated id.
     *
     * @param timeEntry the time entry to store
     * @return the generated id, or -1 on failure
     */
    public int addTimeEntry(TimeEntry timeEntry) {
        String query = "INSERT INTO time_entries(assignment_id, duration_mins, created_at, is_manual, start_time, end_time) VALUES(?, ?, ?, ?, ?, ?);";

        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement preparedStatement = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            preparedStatement.setInt(1, timeEntry.getAssignment().getId());
            preparedStatement.setDouble(2, timeEntry.getDurationMins());
            preparedStatement.setString(3, timeEntry.getCreatedAt());
            preparedStatement.setInt(4, timeEntry.isManual());
            preparedStatement.setString(5, timeEntry.getStartTime());
            preparedStatement.setString(6, timeEntry.getEndTime());

            int affectedRows = preparedStatement.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to add time entry.", e);
        }

        return -1;
    }

    /**
     * Removes all time entry data and resets SQLite id sequences.
     */
    public void clearData() {
        String deleteTimeEntries = "DELETE FROM time_entries;";
        String resetSequences = "DELETE FROM sqlite_sequence;";

        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement()) {
            statement.execute(deleteTimeEntries);
            statement.execute(resetSequences);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to clear time entry data.", e);
        }
    }
}
