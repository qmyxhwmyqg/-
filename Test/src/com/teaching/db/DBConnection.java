package com.teaching.db;

import java.sql.*;
import java.util.Properties;
import java.io.InputStream;
import java.io.FileInputStream;

public class DBConnection {
    private static String url;
    private static String user;
    private static String password;
    
    static {
        try {
            Properties props = new Properties();
            
            // 添加调试信息
            System.out.println("正在加载数据库配置...");
            
            // 方法1：从classpath读取（推荐）
            InputStream is = DBConnection.class.getClassLoader()
                .getResourceAsStream("config.properties");
            
            // 方法2：如果classpath找不到，从文件系统读取
            if (is == null) {
                System.err.println("从classpath读取失败，尝试从当前目录读取...");
                is = new FileInputStream("config.properties");
            }
            
            props.load(is);
            
            url = props.getProperty("db.url");
            user = props.getProperty("db.user");
            password = props.getProperty("db.password");
            
            System.out.println("数据库URL: " + url);
            System.out.println("用户名: " + user);
            
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            System.out.println("数据库驱动加载成功！");
            
        } catch (Exception e) {
            System.err.println("初始化数据库连接失败：");
            e.printStackTrace();
        }
    }
    
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
    
    public static void close(Connection conn, Statement stmt, ResultSet rs) {
        try {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}