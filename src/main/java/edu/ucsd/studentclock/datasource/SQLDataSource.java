package edu.ucsd.studentclock.datasource;

import edu.ucsd.studentclock.model.Course;
import edu.ucsd.studentclock.model.Series;
import edu.ucsd.studentclock.model.Assignment;

import java.sql.*;
import java.util.List;
import java.util.ArrayList;

public class SQLDataSource implements IDataSource {
    private final String url = "jdbc:sqlite:studentclock.db";

    public SQLDataSource() {
        try (Connection connection = DriverManager.getConnection(url); 
             Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON;");
        } catch (SQLException e) {
            e.printStackTrace();
        }

        String createCoursesTable = "CREATE TABLE IF NOT EXISTS courses (" 
                                      + "id INTEGER PRIMARY KEY AUTOINCREMENT, " 
                                      + "name TEXT NOT NULL" 
                                  + ");";
        
        String createSeriesTable = "CREATE TABLE IF NOT EXISTS series ("
                                     + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                                     + "name TEXT NOT NULL, "
                                     + "course_id INTEGER NOT NULL, "
                                     + "FOREIGN KEY(course_id) REFERENCES courses(id) ON DELETE CASCADE"
                                 + ");";
        
        String createAssignmentsTable = "CREATE TABLE IF NOT EXISTS assignments ("
                                          + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                                          + "name TEXT NOT NULL, "
                                          + "start_date TEXT NOT NULL, "
                                          + "end_date TEXT NOT NULL, "
                                          + "late_date TEXT, "
                                          + "series_id INTEGER, "
                                          + "course_id INTEGER NOT NULL, "
                                          + "FOREIGN KEY(course_id) REFERENCES courses(id) ON DELETE CASCADE, "
                                          + "FOREIGN KEY(series_id) REFERENCES series(id) ON DELETE CASCADE"
                                      + ");";

        String createWeeklyHoursTable = "CREATE TABLE IF NOT EXISTS study_time ("
                                          + "weekly_hours INTEGER"
                                          + ");";
     
        try (Connection connection = DriverManager.getConnection(url); 
             Statement statement = connection.createStatement()) {
            statement.execute(createCoursesTable);
            statement.execute(createSeriesTable);
            statement.execute(createAssignmentsTable);
            statement.execute(createWeeklyHoursTable);
        } catch (SQLException e) {
            e.printStackTrace();
        }

        addWeeklyHours();
    }

    public List<Course> getCourses() {
        String query = "SELECT * FROM courses;";
        List<Course> courses = new ArrayList<>();

        try (Connection connection = DriverManager.getConnection(url); 
             Statement statement = connection.createStatement(); 
             ResultSet resultSet = statement.executeQuery(query)) {
            while (resultSet.next()) {
                int id = resultSet.getInt("id");
                String name = resultSet.getString("name");

                Course course = new Course(id, name);
                course.setSeries(getSeriesByCourse(course, connection));
                course.setAssignments(getAssignmentsByCourse(course, connection));

                courses.add(course);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return courses;
    }

    private List<Series> getSeriesByCourse(Course course, Connection connection) throws SQLException {
        String query = "SELECT * FROM series WHERE course_id = ?;";
        List<Series> seriesList = new ArrayList<>();

        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, course.getId());

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    int id = resultSet.getInt("id");
                    String name = resultSet.getString("name");

                    Series series = new Series(name, id, course);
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
                    int id = resultSet.getInt("id");
                    String name = resultSet.getString("name");
                    String startDate = resultSet.getString("start_date");
                    String endDate = resultSet.getString("end_date");
                    String lateDate = resultSet.getString("late_date");
                    int seriesId = resultSet.getInt("series_id");

                    // Look up the series object if series_id is not null
                    Series series = null;
                    if (!resultSet.wasNull()) {
                        series = getSeriesById(seriesId);
                    }

                    Assignment assignment = new Assignment(name, id, startDate, endDate, lateDate, series, course);
                    assignmentsList.add(assignment);
                }
            }
        }

        return assignmentsList;
    }

    public Course getCourseById(int id) {
        String query = "SELECT * FROM courses WHERE id = ?;";

        try (Connection connection = DriverManager.getConnection(url); 
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, id);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    String name = resultSet.getString("name");

                    return new Course(id, name);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public void addCourse(Course course) {
        String query = "INSERT INTO courses(name) VALUES(?);";

        try (Connection connection = DriverManager.getConnection(url); 
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, course.getName());
            preparedStatement.executeUpdate();
        } catch(SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteCourse(int id) {
        String query = "DELETE FROM courses WHERE id = ?;";

        try (Connection connection = DriverManager.getConnection(url); 
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, id);
            preparedStatement.executeUpdate();
        } catch(SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Series> getSeries() {
        String query = "SELECT * FROM series;";
        List<Series> seriesList = new ArrayList<>();

        try (Connection connection = DriverManager.getConnection(url); 
             Statement statement = connection.createStatement(); 
             ResultSet resultSet = statement.executeQuery(query)) {
            while (resultSet.next()) {
                int id = resultSet.getInt("id");
                String name = resultSet.getString("name");
                Course course = getCourseById(resultSet.getInt("course_id"));

                Series series = new Series(name, id, course);
                series.setAssignments(getAssignmentsBySeriesId(series, course, connection));

                seriesList.add(series);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return seriesList;
    }

    private List<Assignment> getAssignmentsBySeriesId(Series series, Course course, Connection connection) throws SQLException {
        String query = "SELECT * FROM assignments WHERE series_id = ?;";
        List<Assignment> assignmentsList = new ArrayList<>();

        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, series.getId());

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    int id = resultSet.getInt("id");
                    String name = resultSet.getString("name");
                    String startDate = resultSet.getString("start_date");
                    String endDate = resultSet.getString("end_date");
                    String lateDate = resultSet.getString("late_date");

                    Assignment assignment = new Assignment(name, id, startDate, endDate, lateDate, series, course);
                    assignmentsList.add(assignment);
                }
            }
        }

        return assignmentsList;
    }

    public Series getSeriesById(int id) {
        String query = "SELECT * FROM series WHERE id = ?;";

        try (Connection connection = DriverManager.getConnection(url); 
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, id);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    String name = resultSet.getString("name");
                    Course course = getCourseById(resultSet.getInt("course_id"));

                    return new Series(name, id, course);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public void addSeries(Series series, int courseId) {
        String query = "INSERT INTO series(name, course_id) VALUES(?, ?);";

        try (Connection connection = DriverManager.getConnection(url); 
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, series.getName());
            preparedStatement.setInt(2, courseId);
            preparedStatement.executeUpdate();
        } catch(SQLException e) {
            e.printStackTrace();
        }
    }
    
    public void deleteSeries(int id) {
        String query = "DELETE FROM series WHERE id = ?;";

        try (Connection connection = DriverManager.getConnection(url); 
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, id);
            preparedStatement.executeUpdate();
        } catch(SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Assignment> getAssignments() {
        String query = "SELECT * FROM assignments;";
        List<Assignment> assignments = new ArrayList<>();

        try (Connection connection = DriverManager.getConnection(url); 
             Statement statement = connection.createStatement(); 
             ResultSet resultSet = statement.executeQuery(query)) {
            while (resultSet.next()) {
                int id = resultSet.getInt("id");
                String name = resultSet.getString("name");
                String startDate = resultSet.getString("start_date");
                String endDate = resultSet.getString("end_date");
                String lateDate = resultSet.getString("late_date");
                int seriesId = resultSet.getInt("series_id");
                Series series = (!resultSet.wasNull()) ? getSeriesById(seriesId) : null;
                Course course = getCourseById(resultSet.getInt("course_id"));

                Assignment assignment = new Assignment(name, id, startDate, endDate, lateDate, series, course);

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
                    int seriesId = resultSet.getInt("series_id");
                    Series series = (!resultSet.wasNull()) ? getSeriesById(seriesId) : null;
                    Course course = getCourseById(resultSet.getInt("course_id"));

                    return new Assignment(name, id, startDate, endDate, lateDate, series, course);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public void addAssignment(Assignment assignment, Integer seriesId, int courseId) {
        String query = "INSERT INTO assignments(name, start_date, end_date, late_date, series_id, course_id) VALUES(?, ?, ?, ?, ?, ?);";

        try (Connection connection = DriverManager.getConnection(url); 
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, assignment.getName());
            preparedStatement.setString(2, assignment.getStartDate());
            preparedStatement.setString(3, assignment.getEndDate());
            preparedStatement.setString(4, assignment.getLateDate());

            if (seriesId != null) {
                preparedStatement.setInt(5, seriesId);
            } else {
                preparedStatement.setNull(5, Types.INTEGER);
            }

            preparedStatement.setInt(6, courseId);

            preparedStatement.executeUpdate();
        } catch(SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteAssignment(int id) {
        String query = "DELETE FROM assignments WHERE id = ?;";

        try (Connection connection = DriverManager.getConnection(url); 
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, id);
            preparedStatement.executeUpdate();
        } catch(SQLException e) {
            e.printStackTrace();
        }
    }

    // Initialize weekly hours to a default of zero
    private void addWeeklyHours() {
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
}
