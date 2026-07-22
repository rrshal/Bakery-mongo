import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DBConnection {
    private static String DB = "jdbc:sqlite:BakeryDatabase.db";

    public static Connection getConnection() throws SQLException {

        Connection con = DriverManager.getConnection(DB);

        // enable foreign keys for cascade and delete etc
        try (Statement s = con.createStatement()) {
            s.execute("PRAGMA foreign_keys = ON;");
        }

        return con;
    }
}
