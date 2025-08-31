/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignment4;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author BahaaEldeen Mahmoud Qasem 120210574
 */
public class StudentHandler {
    
     public static List<Students> getAllStudents() {
        List<Students> students = new ArrayList<>();
        
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM Student")) {
            
            while (rs.next()) {
                Students student = new Students();
                student.setId(rs.getInt("id"));
                student.setName(rs.getString("name"));
                student.setMajor(rs.getString("major"));
                student.setGrade(rs.getDouble("grade"));
                students.add(student);
            }
        } catch (Exception exception) {
            exception.printStackTrace();
        }
        
        return students;
    }
    
    public static boolean addStudent(Students students) {
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO Student (id, name, major, grade) VALUES (?, ?, ?, ?)")) {
            
            pstmt.setInt(1, students.getId());
            pstmt.setString(2, students.getName());
            pstmt.setString(3, students.getMajor());
            pstmt.setDouble(4, students.getGrade());
            
            return pstmt.executeUpdate() > 0;
        } catch (Exception exception) {
            exception.printStackTrace();
            return false;
        }
    }
    
    public static boolean updateStudent(Students students) {
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "UPDATE Student SET name=?, major=?, grade=? WHERE id=?")) {
            
            pstmt.setString(1, students.getName());
            pstmt.setString(2, students.getMajor());
            pstmt.setDouble(3, students.getGrade());
            pstmt.setInt(4, students.getId());
            
            return pstmt.executeUpdate() > 0;
        } catch (Exception exception) {
            exception.printStackTrace();
            return false;
        }
    }
    
    public static boolean deleteStudent(int id) {
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "DELETE FROM Student WHERE id=?")) {
            
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (Exception exception) {
            exception.printStackTrace();
            return false;
        }
    }
    
    public static boolean registerCourse(int studentId, int courseId) {
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO Registration (student_id, course_id) VALUES (?, ?)")) {
            
            pstmt.setInt(1, studentId);
            pstmt.setInt(2, courseId);
            
            return pstmt.executeUpdate() > 0;
        } catch (Exception exception) {
            exception.printStackTrace();
            return false;
        }
    }
    
    public static ResultSet executeQuery(String query) throws SQLException, ClassNotFoundException {
        Connection connectionDB = DatabaseHelper.getConnection();
        Statement statement = connectionDB.createStatement();
        return statement.executeQuery(query);
    }
    
}
