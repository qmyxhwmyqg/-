package com.teaching.service;

import com.teaching.model.User;
import com.teaching.db.DBConnection;
import java.sql.*;

public class UserService {
    
    public User login(String username, String password, String userType) {
        // 首先查询 USER_PASS 表验证用户名和密码
        String sql = "SELECT up.ID, up.AUTHORITY, " +
                    "CASE up.AUTHORITY " +
                    "  WHEN 'STUDENT' THEN (SELECT NAME FROM STUDENT WHERE ID = up.ID) " +
                    "  WHEN 'TEACHER' THEN (SELECT NAME FROM TEACHER WHERE ID = up.ID) " +
                    "  ELSE up.ID " +  
                    "END as NAME " +
                    "FROM USER_PASS up " +
                    "WHERE up.ID = ? AND up.PASSWD = ? AND up.AUTHORITY = ?";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setString(3, getAuthorityFromUserType(userType));
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                User user = new User();
                user.setId(rs.getString("ID"));
                user.setUsername(rs.getString("ID"));
                user.setPassword(password);
                user.setName(rs.getString("NAME"));
                user.setType(userType);
                return user;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("登录查询失败：" + e.getMessage());
        } finally {
            DBConnection.close(conn, pstmt, rs);
        }
        
        return null;
    }
    
    // 通用登录方法
    public User login(String username, String password) {
        String sql = "SELECT up.ID, up.AUTHORITY, " +
                    "CASE up.AUTHORITY " +
                    "  WHEN 'STUDENT' THEN (SELECT NAME FROM STUDENT WHERE ID = up.ID) " +
                    "  WHEN 'TEACHER' THEN (SELECT NAME FROM TEACHER WHERE ID = up.ID) " +
                    "  ELSE up.ID " +  
                    "END as NAME " +
                    "FROM USER_PASS up " +
                    "WHERE up.ID = ? AND up.PASSWD = ?";
        
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                User user = new User();
                user.setId(rs.getString("ID"));
                user.setUsername(rs.getString("ID"));
                user.setPassword(password);
                user.setName(rs.getString("NAME"));
                user.setType(getUserTypeFromAuthority(rs.getString("AUTHORITY")));
                return user;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("通用登录查询失败：" + e.getMessage());
        } finally {
            DBConnection.close(conn, pstmt, rs);
        }
        
        return null;
    }
    
    // 将用户类型转换为权限字符串
    private String getAuthorityFromUserType(String userType) {
        switch (userType) {
            case "1": return "STUDENT";
            case "2": return "TEACHER";
            case "3": return "ADMIN";
            default: return "";
        }
    }
    
    // 将权限字符串转换为用户类型
    private String getUserTypeFromAuthority(String authority) {
        switch (authority) {
            case "STUDENT": return "1";
            case "TEACHER": return "2";
            case "ADMIN": return "3";
            default: return "0";
        }
    }
}