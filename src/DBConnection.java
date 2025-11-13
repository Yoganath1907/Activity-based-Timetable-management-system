// DBConnection.java
// VIGNESH T
// 2117240020406

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/timetable_db";
    private static final String USER = "root";
    private static final String PASSWORD = "SS2006210"; // Change this
    
    // Get database connection
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
    
    // Initialize database and table
    public static void initDB() {
        try (Connection conn = getConnection(); 
             Statement stmt = conn.createStatement()) {
            
            stmt.execute("CREATE DATABASE IF NOT EXISTS timetable_db");
            stmt.execute("USE timetable_db");
            
            String createTable = """
                CREATE TABLE IF NOT EXISTS activities (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    course_name VARCHAR(100),
                    faculty VARCHAR(100),
                    room VARCHAR(50),
                    activity_date DATE,
                    start_time TIME,
                    end_time TIME,
                    section VARCHAR(20)
                )
            """;
            stmt.execute(createTable);
            
            System.out.println("Database initialized successfully!");
            
        } catch (SQLException e) {
            System.err.println("Database initialization error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // Save activity to database
    public static boolean saveActivity(Activity activity) {
        String sql = """
            INSERT INTO activities 
            (course_name, faculty, room, activity_date, start_time, end_time, section) 
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;
        
        try (Connection conn = getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, activity.getCourseName());
            ps.setString(2, activity.getFaculty());
            ps.setString(3, activity.getRoom());
            ps.setDate(4, Date.valueOf(activity.getDate()));
            ps.setTime(5, Time.valueOf(activity.getStartTime()));
            ps.setTime(6, Time.valueOf(activity.getEndTime()));
            ps.setString(7, activity.getSection());
            
            return ps.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error saving activity: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    // Get all activities from database
    public static List<Activity> getAllActivities() {
        List<Activity> activities = new ArrayList<>();
        String sql = "SELECT * FROM activities ORDER BY activity_date, start_time";
        
        try (Connection conn = getConnection(); 
             Statement stmt = conn.createStatement(); 
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Activity a = new Activity(
                    rs.getString("course_name"),
                    rs.getString("faculty"),
                    rs.getString("room"),
                    rs.getDate("activity_date").toLocalDate(),
                    rs.getTime("start_time").toLocalTime(),
                    rs.getTime("end_time").toLocalTime(),
                    rs.getString("section")
                );
                a.setId(rs.getInt("id"));
                activities.add(a);
            }
            
        } catch (SQLException e) {
            System.err.println("Error retrieving activities: " + e.getMessage());
            e.printStackTrace();
        }
        
        return activities;
    }
    
    // Delete activity from database
    public static boolean deleteActivity(int id) {
        String sql = "DELETE FROM activities WHERE id = ?";
        
        try (Connection conn = getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error deleting activity: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}


