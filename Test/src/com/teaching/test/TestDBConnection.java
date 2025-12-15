package com.teaching.test;

import com.teaching.db.DBConnection;
import java.sql.Connection;

public class TestDBConnection {
    public static void main(String[] args) {
        try {
            Connection conn = DBConnection.getConnection();
            System.out.println("DBConnection 工作正常！");
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
