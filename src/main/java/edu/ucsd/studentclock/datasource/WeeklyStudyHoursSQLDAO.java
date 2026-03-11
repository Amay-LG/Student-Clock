package edu.ucsd.studentclock.datasource;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class WeeklyStudyHoursSQLDAO implements IWeeklyStudyHoursDAO {
    private static final String url = "jdbc:sqlite:studentclock.db?foreign_keys=on";

    public WeeklyStudyHoursSQLDAO() {
        addWeeklyHours();
    }

    public void addWeeklyHours() {
        String query = "INSERT INTO study_time(weekly_hours) VALUES(?);";

        try (Connection connection = DriverManager.getConnection(url); 
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, 0);
            preparedStatement.executeUpdate();
        } catch(SQLException e) {
            e.printStackTrace();
        }
    }

    public int getWeeklyHours() {
        String query = "SELECT * FROM study_time;";
        List<Integer> hoursList = new ArrayList<>();

        try (Connection connection = DriverManager.getConnection(url); 
             Statement statement = connection.createStatement(); 
             ResultSet resultSet = statement.executeQuery(query)) {
            while (resultSet.next()) {
                int id = resultSet.getInt("weekly_hours");
                hoursList.add(id);
            }

            return hoursList.get(0); // only entry so return index 0 by default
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
        String deleteWeeklyStudyHours = "DELETE FROM study_time;";
        String resetSequences = "DELETE FROM sqlite_sequence;";

        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement()) {
            statement.execute(deleteWeeklyStudyHours);
            statement.execute(resetSequences);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
