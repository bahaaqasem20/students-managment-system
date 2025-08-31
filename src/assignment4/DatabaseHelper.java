/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignment4;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 *
 * @author BahaaEldeen Mahmoud Qasem 120210574
 */
public class DatabaseHelper {

    private static final String URL = "jdbc:mysql://127.0.0.1:3306/student_db";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException, ClassNotFoundException {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    public static void initializeDatabase() {
        try (Connection conn = getConnection();
                Statement stmt = conn.createStatement()) {

            String createStudentTable = "CREATE TABLE IF NOT EXISTS Student ("
                    + "id INT PRIMARY KEY, "
                    + "name VARCHAR(100) NOT NULL, "
                    + "major VARCHAR(50), "
                    + "grade DECIMAL(5,2))";

            String createCourseTable = "CREATE TABLE IF NOT EXISTS Course ("
                    + "id INT PRIMARY KEY, "
                    + "name VARCHAR(100) NOT NULL, "
                    + "room VARCHAR(20))";

            String createRegistrationTable = "CREATE TABLE IF NOT EXISTS Registration ("
                    + "student_id INT, "
                    + "course_id INT, "
                    + "PRIMARY KEY (student_id, course_id), "
                    + "FOREIGN KEY (student_id) REFERENCES Student(id) ON DELETE CASCADE, "
                    + "FOREIGN KEY (course_id) REFERENCES Course(id) ON DELETE CASCADE)";

            stmt.execute(createStudentTable);
            stmt.execute(createCourseTable);
            stmt.execute(createRegistrationTable);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
