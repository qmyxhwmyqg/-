package com.teaching.service;

import com.teaching.db.DBConnection;
import java.sql.*;
import java.util.*; 

public class SelectService {
    
    public boolean selectCourse(String studentId, String courseId) {
        String sql = "INSERT INTO COURSE_SELECT (STUDENT_ID, COURSE_ID, SELECT_TIME) VALUES (?, ?, GETDATE())";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, studentId);
            pstmt.setString(2, courseId);
            
            int rows = pstmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBConnection.close(conn, pstmt, null);
        }
    }
    
    public boolean dropCourse(String studentId, String courseId) {
        String sql = "DELETE FROM COURSE_SELECT WHERE STUDENT_ID = ? AND COURSE_ID = ?";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, studentId);
            pstmt.setString(2, courseId);
            
            int rows = pstmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBConnection.close(conn, pstmt, null);
        }
    }
    
    public List<Map<String, Object>> getMyCourses(String studentId) {
        List<Map<String, Object>> courses = new ArrayList<>();
        String sql = "SELECT c.ID as COURSE_ID, c.NAME as COURSE_NAME, " +
                    "t.NAME as TEACHER_NAME, c.CREDIT_HOUR, c.PERIOD, " +
                    "c.CLASSTIME, c.CLASSROOM, s.SCORE " +  // 注意：从SCORE表获取成绩
                    "FROM COURSE_SELECT cs " +
                    "JOIN COURSE c ON cs.COURSE = c.ID " +    // 修正表连接
                    "JOIN TEACHER t ON c.TEACHER = t.ID " +
                    "JOIN SCORE s ON cs.STUDENT = s.STUDENT AND cs.COURSE = s.COURSE " +  // 添加成绩表连接
                    "WHERE cs.STUDENT = ? " +
                    "ORDER BY c.ID";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, studentId);
            rs = pstmt.executeQuery();
            
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();
            
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                for (int i = 1; i <= columnCount; i++) {
                    row.put(metaData.getColumnName(i), rs.getObject(i));
                }
                courses.add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.close(conn, pstmt, rs);
        }
        
        return courses;
    }
}