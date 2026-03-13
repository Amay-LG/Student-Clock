package edu.ucsd.studentclock.datasource;

import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * SQLite-backed data access object for weekly study hours.
 */
public class WeeklyStudyHoursSQLDAO implements IWeeklyStudyHoursDAO {
    private static final String URL = "jdbc:sqlite:studentclock.db?foreign_keys=on";
    private static final Logger LOGGER = Logger.getLogger(WeeklyStudyHoursSQLDAO.class.getName());

    public int getWeeklyHours() {
        String query = "SELECT weekly_hours FROM study_time LIMIT 1;";

        try (Connection connection = DriverManager.getConnection(URL);
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {
            if (resultSet.next()) {
                return resultSet.getInt("weekly_hours");
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to load weekly study hours.", e);
        }

        return 0;
    }

    public void setWeeklyHours(int hours) {
        String query = "UPDATE study_time SET weekly_hours = ?;";

        try (Connection connection = DriverManager.getConnection(URL);
             PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setInt(1, hours);
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to update weekly study hours.", e);
        }
    }

    public void clearData() {
        String query = "UPDATE study_time SET weekly_hours = 0;";

        try (Connection connection = DriverManager.getConnection(URL);
             Statement statement = connection.createStatement()) {
            statement.execute(query);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to clear weekly study hours.", e);
        }
    }
}
