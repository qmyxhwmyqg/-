package com.teaching.dao;

import com.teaching.db.DBConnection;
import com.teaching.model.Course;
import java.sql.*;
import java.util.*;

public class CourseDAO {
    
    // 获取所有课程
    public List<Course> getAllCourses() {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT c.*, t.NAME as TEACHER_NAME, cs.DESCRIPTION as STATE_DESC " +
                    "FROM COURSE c " +
                    "LEFT JOIN TEACHER t ON c.TEACHER = t.ID " +
                    "LEFT JOIN COURSE_STATE cs ON c.STATE = cs.CODE " +
                    "ORDER BY c.ID";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Course course = new Course();
                course.setId(rs.getString("ID"));
                course.setName(rs.getString("NAME"));
                course.setTeacherId(rs.getString("TEACHER"));
                course.setTeacherName(rs.getString("TEACHER_NAME"));
                course.setCreditHour(rs.getInt("CREDIT_HOUR"));
                course.setPeriod(rs.getInt("PERIOD"));
                course.setClassTime(rs.getString("CLASSTIME"));
                course.setClassroom(rs.getString("CLASSROOM"));
                course.setIntro(rs.getString("INTRO"));
                course.setState(rs.getString("STATE"));
                course.setStateDescription(rs.getString("STATE_DESC"));
                courses.add(course);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.close(conn, pstmt, rs);
        }
        
        return courses;
    }
    
    // 根据状态获取课程
    public List<Course> getCoursesByState(String state) {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT c.*, t.NAME as TEACHER_NAME FROM COURSE c " +
                    "LEFT JOIN TEACHER t ON c.TEACHER = t.ID " +
                    "WHERE c.STATE = ? " +
                    "ORDER BY c.ID";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, state);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Course course = new Course();
                course.setId(rs.getString("ID"));
                course.setName(rs.getString("NAME"));
                course.setTeacherId(rs.getString("TEACHER"));
                course.setTeacherName(rs.getString("TEACHER_NAME"));
                course.setCreditHour(rs.getInt("CREDIT_HOUR"));
                course.setPeriod(rs.getInt("PERIOD"));
                course.setClassTime(rs.getString("CLASSTIME"));
                course.setClassroom(rs.getString("CLASSROOM"));
                course.setIntro(rs.getString("INTRO"));
                course.setState(rs.getString("STATE"));
                courses.add(course);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.close(conn, pstmt, rs);
        }
        
        return courses;
    }
    
    // 获取教师所授课程
    public List<Course> getCoursesByTeacher(String teacherId) {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT c.*, cs.DESCRIPTION as STATE_DESC FROM COURSE c " +
                    "LEFT JOIN COURSE_STATE cs ON c.STATE = cs.CODE " +
                    "WHERE c.TEACHER = ? " +
                    "ORDER BY c.ID";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, teacherId);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Course course = new Course();
                course.setId(rs.getString("ID"));
                course.setName(rs.getString("NAME"));
                course.setTeacherId(teacherId);
                course.setCreditHour(rs.getInt("CREDIT_HOUR"));
                course.setPeriod(rs.getInt("PERIOD"));
                course.setClassTime(rs.getString("CLASSTIME"));
                course.setClassroom(rs.getString("CLASSROOM"));
                course.setIntro(rs.getString("INTRO"));
                course.setState(rs.getString("STATE"));
                course.setStateDescription(rs.getString("STATE_DESC"));
                courses.add(course);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.close(conn, pstmt, rs);
        }
        
        return courses;
    }
    
    // 添加课程
    public boolean addCourse(Course course) {
        String sql = "INSERT INTO COURSE (ID, NAME, TEACHER, CREDIT_HOUR, PERIOD, " +
                    "CLASSTIME, CLASSROOM, INTRO, STATE) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, course.getId());
            pstmt.setString(2, course.getName());
            pstmt.setString(3, course.getTeacherId());
            pstmt.setInt(4, course.getCreditHour());
            pstmt.setInt(5, course.getPeriod());
            pstmt.setString(6, course.getClassTime());
            pstmt.setString(7, course.getClassroom());
            pstmt.setString(8, course.getIntro());
            pstmt.setString(9, course.getState());
            
            int rows = pstmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBConnection.close(conn, pstmt, null);
        }
    }
    
    // 更新课程
    public boolean updateCourse(Course course) {
        String sql = "UPDATE COURSE SET NAME=?, TEACHER=?, CREDIT_HOUR=?, PERIOD=?, " +
                    "CLASSTIME=?, CLASSROOM=?, INTRO=?, STATE=? WHERE ID=?";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, course.getName());
            pstmt.setString(2, course.getTeacherId());
            pstmt.setInt(3, course.getCreditHour());
            pstmt.setInt(4, course.getPeriod());
            pstmt.setString(5, course.getClassTime());
            pstmt.setString(6, course.getClassroom());
            pstmt.setString(7, course.getIntro());
            pstmt.setString(8, course.getState());
            pstmt.setString(9, course.getId());
            
            int rows = pstmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBConnection.close(conn, pstmt, null);
        }
    }
    
    // 删除课程
    public boolean deleteCourse(String courseId) {
        String sql = "DELETE FROM COURSE WHERE ID = ?";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, courseId);
            
            int rows = pstmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBConnection.close(conn, pstmt, null);
        }
    }
    public List<Course> getPendingCourses() {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT c.*, t.NAME as TEACHER_NAME, cs.DESCRIPTION as STATE_DESC " +
                    "FROM COURSE c " +
                    "LEFT JOIN TEACHER t ON c.TEACHER = t.ID " +
                    "LEFT JOIN COURSE_STATE cs ON c.STATE = cs.CODE " +
                    "WHERE c.STATE IN ('0', '1', '2') " +  // 0:新增申请, 1:删除申请, 2:修改申请
                    "ORDER BY c.STATE, c.ID";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Course course = new Course();
                course.setId(rs.getString("ID"));
                course.setName(rs.getString("NAME"));
                course.setTeacherId(rs.getString("TEACHER"));
                course.setTeacherName(rs.getString("TEACHER_NAME"));
                course.setCreditHour(rs.getInt("CREDIT_HOUR"));
                course.setPeriod(rs.getInt("PERIOD"));
                course.setClassTime(rs.getString("CLASSTIME"));
                course.setClassroom(rs.getString("CLASSROOM"));
                course.setIntro(rs.getString("INTRO"));
                course.setState(rs.getString("STATE"));
                course.setStateDescription(rs.getString("STATE_DESC"));
                courses.add(course);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.close(conn, pstmt, rs);
        }
        
        return courses;
    }

    // 批量更新课程状态
    public boolean batchUpdateCourseState(String[] courseIds, String newState) {
        if (courseIds == null || courseIds.length == 0) return false;
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);
            
            String sql = "UPDATE COURSE SET STATE = ? WHERE ID = ?";
            pstmt = conn.prepareStatement(sql);
            
            for (String courseId : courseIds) {
                pstmt.setString(1, newState);
                pstmt.setString(2, courseId);
                pstmt.addBatch();
            }
            
            int[] results = pstmt.executeBatch();
            conn.commit();
            
            for (int result : results) {
                if (result < 0) return false;
            }
            return true;
            
        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (conn != null) conn.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
            DBConnection.close(conn, pstmt, null);
        }
    }
}