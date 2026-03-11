package edu.ucsd.studentclock.datasource;

import edu.ucsd.studentclock.model.Course;
import edu.ucsd.studentclock.model.Series;
import edu.ucsd.studentclock.model.Assignment;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AssignmentSQLDAO implements IAssignmentDAO {
    private static final String url = "jdbc:sqlite:studentclock.db?foreign_keys=on";

    private ICourseDAO courseDAO;
    private ISeriesDAO seriesDAO;
    private ITimeEntryDAO timeEntryDAO;

    public AssignmentSQLDAO() {
        this.courseDAO = null;
        this.seriesDAO = null;
        this.timeEntryDAO = null;
    }

    public void setCourseDAO(ICourseDAO courseDAO) {
        this.courseDAO = courseDAO;
    }

    public void setSeriesDAO(ISeriesDAO seriesDAO) {
        this.seriesDAO = seriesDAO;
    }

    public void setTimeEntryDAO(ITimeEntryDAO timeEntryDAO) {
        this.timeEntryDAO = timeEntryDAO;
    }

    public List<Assignment> getAssignments() {
        String query = "SELECT * FROM assignments;";
        List<Assignment> assignments = new ArrayList<>();

        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {
            while (resultSet.next()) {
                String name = resultSet.getString("name");
                int id = resultSet.getInt("id");
                String startDate = resultSet.getString("start_date");
                String endDate = resultSet.getString("end_date");
                String lateDate = resultSet.getString("late_date");
                boolean isDone = resultSet.getInt("is_done") == 1;
                int estimatedHours = resultSet.getInt("estimated_hours");
                int seriesId = resultSet.getInt("series_id");
                Series series = (!resultSet.wasNull()) ? seriesDAO.getShallowSeriesById(seriesId, connection) : null;
                Course course = courseDAO.getShallowCourseById(resultSet.getInt("course_id"), connection);

                Assignment assignment = new Assignment(name, id, startDate, endDate, lateDate, isDone, series, course, estimatedHours);
                // Load total minutes worked from time_entries table
                double totalMinutes = timeEntryDAO.getTotalMinutesWorked(id, connection);
                assignment.addMinutes(totalMinutes);

                assignments.add(assignment);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return assignments;
    }

    public Assignment getAssignmentById(int id) {
        String query = "SELECT * FROM assignments WHERE id = ?;";

        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, id);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    String name = resultSet.getString("name");
                    String startDate = resultSet.getString("start_date");
                    String endDate = resultSet.getString("end_date");
                    String lateDate = resultSet.getString("late_date");
                    boolean isDone = resultSet.getInt("is_done") == 1;
                    int estimatedHours = resultSet.getInt("estimated_hours");
                    int seriesId = resultSet.getInt("series_id");
                    Series series = (!resultSet.wasNull()) ? seriesDAO.getShallowSeriesById(seriesId, connection) : null;
                    Course course = courseDAO.getShallowCourseById(resultSet.getInt("course_id"), connection);

                    Assignment assignment = new Assignment(name, id, startDate, endDate, lateDate, isDone, series, course, estimatedHours);
                    // Load total minutes worked from time_entries table
                    double totalMinutes = timeEntryDAO.getTotalMinutesWorked(id, connection);
                    assignment.addMinutes(totalMinutes);

                    return assignment;
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public int addAssignment(Assignment assignment, Integer seriesId, int courseId) {
        System.out.println("DEBUG: addAssignment called with: " + assignment.getName() + ", seriesId=" + seriesId + ", courseId=" + courseId);

        String query = "INSERT INTO assignments(name, start_date, end_date, late_date, is_done, estimated_hours, series_id, course_id) VALUES(?, ?, ?, ?, ?, ?, ?, ?);";

        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, assignment.getName());
            preparedStatement.setString(2, assignment.getStartDate());
            preparedStatement.setString(3, assignment.getEndDate());

            String lateDate = assignment.getLateDate();

            if (lateDate != null) {
                preparedStatement.setString(4, lateDate);
            } else {
                preparedStatement.setNull(4, Types.VARCHAR);
            }

            preparedStatement.setInt(5, assignment.isDone() ? 1 : 0);
            preparedStatement.setInt(6, assignment.getEstimatedHours());

            if (seriesId != null) {
                preparedStatement.setInt(7, seriesId);
            } else {
                preparedStatement.setNull(7, Types.INTEGER);
            }

            preparedStatement.setInt(8, courseId);

            int affectedRows = preparedStatement.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int id = generatedKeys.getInt(1);
                        System.out.println("DEBUG: Assignment inserted successfully with ID: " + id);
                        return id;
                    }
                }
            }
            System.out.println("DEBUG: No rows affected or no generated keys");
        } catch(SQLException e) {
            System.out.println("DEBUG: SQLException in addAssignment: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("DEBUG: addAssignment returning -1 (failure)");
        return -1;
    }

    public void updateAssignmentDoneStatus(int id, boolean isDone) {
        String query = "UPDATE assignments SET is_done = ? WHERE id = ?;";

        try (Connection connection = DriverManager.getConnection(url);
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, isDone ? 1 : 0);
            preparedStatement.setInt(2, id);
            preparedStatement.executeUpdate();
        } catch(SQLException e) {
            e.printStackTrace();
        }
    }

    public void clearData() {
        String deleteAssignments = "DELETE FROM assignments;";
        String resetSequences = "DELETE FROM sqlite_sequence;";

        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement()) {
            statement.execute(deleteAssignments);
            statement.execute(resetSequences);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
