package gym_system;

import java.sql.Connection;
import java.sql.DriverManager;

/**
 * Oracle DB connection helper (matches sec6_db / sheet7_db pattern).
 */
public class dbConn {

    public static Connection DBConnection() {
        Connection conn = null;
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            // cmd: SQLPLUS / AS SYSDBA
            // CREATE USER gym IDENTIFIED BY 123;
            // GRANT CONNECT, RESOURCE TO gym;
            // ALTER USER gym QUOTA UNLIMITED ON USERS;
            conn = DriverManager.getConnection("jdbc:oracle:thin:gym/123@localhost:1521/XE");
        } catch (Exception ex) {
            System.out.println(ex.toString());
        }
        return conn;
    }
}
