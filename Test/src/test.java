import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.*;
import java.io.InputStream;
public class test {
private static final String URL = "jdbc:sqlserver://localhost:1433;databaseName=test";
private static final String USER = "sa";
private static final String PASSWORD = "594212";

public static void main(String[] args) {
try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD)) {
System.out.println("成功连接到数据库！");
} catch (SQLException e) {
System.err.println("数据库连接失败: " + e.getMessage());
}
}
}