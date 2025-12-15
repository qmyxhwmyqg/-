package com.teaching.service;

import com.teaching.dao.CourseDAO;
import com.teaching.dao.CourseSelectDAO;
import com.teaching.model.Course;
import com.teaching.db.DBConnection;
import java.sql.*;
import java.util.*;

public class CourseService {
    private CourseDAO courseDAO = new CourseDAO();
    private CourseSelectDAO selectDAO = new CourseSelectDAO();
    
    // 原有方法
    public List<Course> getAvailableCourses() {
        return courseDAO.getCoursesByState("3");
    }
    
    public List<Course> getTeacherCourses(String teacherId) {
        return courseDAO.getCoursesByTeacher(teacherId);
    }
    
    public boolean applyNewCourse(Course course) {
        course.setState("0");
        return courseDAO.addCourse(course);
    }
    
    public boolean applyModifyCourse(Course course) {
        course.setState("2"); // 修改申请状态
        return courseDAO.updateCourse(course);
    }

    public boolean applyDeleteCourse(String courseId) {
        Course course = getCourseById(courseId);
        if (course != null) {
            // 检查是否有学生选课
            int count = selectDAO.getStudentCountByCourse(courseId);
            if (count > 0) {
                return false; // 有学生选课，不能删除
            }
            
            // 提交删除申请
            course.setState("1"); // 删除申请状态
            return courseDAO.updateCourse(course);
        }
        return false;
    }
    
    public Course getCourseById(String courseId) {
        List<Course> courses = courseDAO.getAllCourses();
        for (Course course : courses) {
            if (course.getId().equals(courseId)) {
                return course;
            }
        }
        return null;
    }
    
    public boolean approveCourse(String courseId, String newState) {
        Course course = getCourseById(courseId);
        if (course != null) {
            course.setState(newState);
            return courseDAO.updateCourse(course);
        }
        return false;
    }
    
    // 新增方法 - 管理员功能
    public List<Course> getPendingCourses() {
        return courseDAO.getAllCourses().stream()
            .filter(course -> {
                String state = course.getState();
                return "0".equals(state) || "1".equals(state) || "2".equals(state);
            })
            .toList();
    }
    
    public List<Course> getCoursesByState(String state) {
        // 临时实现，应该调用 DAO 方法
        List<Course> allCourses = courseDAO.getAllCourses();
        List<Course> filteredCourses = new ArrayList<>();
        
        for (Course course : allCourses) {
            if (state.equals(course.getState())) {
                filteredCourses.add(course);
            }
        }
        return filteredCourses;
    }
    
    public List<Course> getAllCourses() {
        return courseDAO.getAllCourses();
    }
    
    public boolean batchApproveCourses(String[] courseIds, String[] newStates) {
        if (courseIds == null || newStates == null || 
            courseIds.length != newStates.length) {
            return false;
        }
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);
            
            String sql = "UPDATE COURSE SET STATE = ? WHERE ID = ?";
            pstmt = conn.prepareStatement(sql);
            
            for (int i = 0; i < courseIds.length; i++) {
                pstmt.setString(1, newStates[i]);
                pstmt.setString(2, courseIds[i]);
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
    
    public boolean batchUpdateCourseState(String[] courseIds, String newState) {
        if (courseIds == null || courseIds.length == 0) return false;
        
        String[] newStates = new String[courseIds.length];
        Arrays.fill(newStates, newState);
        return batchApproveCourses(courseIds, newStates);
    }
    
    public boolean arrangeCourses(String[] courseIds, String classTime, String classroom) {
        if (courseIds == null || courseIds.length == 0) return false;
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);
            
            String sql = "UPDATE COURSE SET CLASSTIME = ?, CLASSROOM = ?, STATE = '3' WHERE ID = ?";
            pstmt = conn.prepareStatement(sql);
            
            for (String courseId : courseIds) {
                pstmt.setString(1, classTime);
                pstmt.setString(2, classroom);
                pstmt.setString(3, courseId);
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
    
    public Map<String, Integer> getSystemStatistics() {
        Map<String, Integer> stats = new HashMap<>();
        List<Course> allCourses = getAllCourses();
        
        int totalCourses = allCourses.size();
        int availableCourses = 0;
        int pendingCourses = 0;
        int arrangeCourses = 0;
        
        for (Course course : allCourses) {
            String state = course.getState();
            if ("3".equals(state)) {
                availableCourses++;
            } else if ("0".equals(state) || "1".equals(state) || "2".equals(state)) {
                pendingCourses++;
            } else if ("4".equals(state)) {
                arrangeCourses++;
            }
        }
        
        stats.put("totalCourses", totalCourses);
        stats.put("availableCourses", availableCourses);
        stats.put("pendingCourses", pendingCourses);
        stats.put("arrangeCourses", arrangeCourses);
        
        return stats;
    }
    public boolean selectCourse(String studentId, String courseId) {
        String sql = "INSERT INTO SCORE (STUDENT, COURSE, SCORE) VALUES (?, ?, NULL)";
        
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
        String sql = "DELETE FROM SCORE WHERE STUDENT = ? AND COURSE = ?";
        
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
}