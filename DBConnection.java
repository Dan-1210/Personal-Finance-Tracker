import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/myproject?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    private static final String USER = "root";       // your MySQL username
    private static final String PASSWORD = "Danya@123"; // your MySQL password

    public static Connection getConnection() throws SQLException {
        try {
            // Explicitly load driver
            Class.forName("com.mysql.cj.jdbc.Driver"); 
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL Driver not found! Add the connector JAR to classpath.");
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
