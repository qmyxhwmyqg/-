package com.teaching.dao;

import com.teaching.db.DBConnection;
import java.sql.*;

public class CourseSelectDAO {
    
    // 获取课程学生人数
    public int getStudentCountByCourse(String courseId) {
        String sql = "SELECT COUNT(*) as count FROM COURSE_SELECT WHERE COURSE_ID = ?";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, courseId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("count");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.close(conn, pstmt, rs);
        }
        
        return 0;
    }
}