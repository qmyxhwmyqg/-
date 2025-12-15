package com.teaching.service;

import com.teaching.db.DBConnection;
import java.sql.*;
import java.util.*;

public class StudentManagementService {
    
    // 根据课程ID获取选课学生
	public List<Map<String, Object>> getStudentsByCourse(String courseId) {
	    List<Map<String, Object>> students = new ArrayList<>();
	    String sql = "SELECT s.ID as STUDENT_ID, s.NAME as STUDENT_NAME, s.CLASS, " +
	                "sc.SCORE, sc.STUDENT as STUDENT_ID_FK, sc.COURSE as COURSE_ID " +
	                "FROM STUDENT s " +
	                "JOIN SCORE sc ON s.ID = sc.STUDENT " +  // 从SCORE表获取
	                "WHERE sc.COURSE = ? " +
	                "ORDER BY s.ID";
	    
	    Connection conn = null;
	    PreparedStatement pstmt = null;
	    ResultSet rs = null;
	    
	    try {
	        conn = DBConnection.getConnection();
	        pstmt = conn.prepareStatement(sql);
	        pstmt.setString(1, courseId);
	        rs = pstmt.executeQuery();
	        
	        while (rs.next()) {
	            Map<String, Object> student = new HashMap<>();
	            student.put("STUDENT_ID", rs.getString("STUDENT_ID"));
	            student.put("STUDENT_NAME", rs.getString("STUDENT_NAME"));
	            student.put("CLASS", rs.getString("CLASS"));
	            student.put("SCORE", rs.getBigDecimal("SCORE"));
	            // 注意：COURSE_SELECT视图没有SELECT_TIME字段，移除此字段
	            students.add(student);
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    } finally {
	        DBConnection.close(conn, pstmt, rs);
	    }
	    
	    return students;
	}

	// 修改 updateStudentGrade 方法
	public boolean updateStudentGrade(String studentId, String courseId, float grade) {
	    String sql = "UPDATE SCORE SET SCORE = ? " +
	                "WHERE STUDENT = ? AND COURSE = ?";
	    
	    Connection conn = null;
	    PreparedStatement pstmt = null;
	    
	    try {
	        conn = DBConnection.getConnection();
	        pstmt = conn.prepareStatement(sql);
	        pstmt.setFloat(1, grade);
	        pstmt.setString(2, studentId);
	        pstmt.setString(3, courseId);
	        
	        int rows = pstmt.executeUpdate();
	        return rows > 0;
	        
	    } catch (SQLException e) {
	        e.printStackTrace();
	        return false;
	    } finally {
	        DBConnection.close(conn, pstmt, null);
	    }
	}
    
    // 获取课程信息
    public Map<String, Object> getCourseInfo(String courseId) {
        String sql = "SELECT c.ID, c.NAME, c.CREDIT_HOUR, t.NAME as TEACHER_NAME " +
                    "FROM COURSE c " +
                    "JOIN TEACHER t ON c.TEACHER = t.ID " +
                    "WHERE c.ID = ?";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, courseId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Map<String, Object> course = new HashMap<>();
                course.put("COURSE_ID", rs.getString("ID"));
                course.put("COURSE_NAME", rs.getString("NAME"));
                course.put("CREDIT_HOUR", rs.getInt("CREDIT_HOUR"));
                course.put("TEACHER_NAME", rs.getString("TEACHER_NAME"));
                return course;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.close(conn, pstmt, rs);
        }
        
        return null;
    }
}