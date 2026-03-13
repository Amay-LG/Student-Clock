package edu.ucsd.studentclock.datasource;

import java.sql.*;

public class WeeklyStudyHoursSQLDAO implements IWeeklyStudyHoursDAO {
    private static final String url = "jdbc:sqlite:studentclock.db?foreign_keys=on";

    public WeeklyStudyHoursSQLDAO() {}
    
    public int getWeeklyHours() {
        String query = "SELECT weekly_hours FROM study_time LIMIT 1;";

        try (Connection connection = DriverManager.getConnection(url); 
             Statement statement = connection.createStatement(); 
             ResultSet resultSet = statement.executeQuery(query)) {
            if (resultSet.next()) {
                return resultSet.getInt("weekly_hours");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return 0;
    }

    public void setWeeklyHours(int hours) {
        String query = "UPDATE study_time SET weekly_hours = ?;";

        try (Connection connection = DriverManager.getConnection(url); 
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, hours);
            preparedStatement.executeUpdate();
        } catch(SQLException e) {
            e.printStackTrace();
        }
    }

    public void clearData() {
        String resetWeeklyStudyHours = "UPDATE study_time SET weekly_hours = 0;";

        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement()) {
            statement.execute(resetWeeklyStudyHours);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
