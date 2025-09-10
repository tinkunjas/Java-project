package project.employee.database;
import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Database management utility class.
 * Handles database connections, configuration, and database structure initialization.
 * Provides centralized database access for the entire application.
 */
public class DatabaseManager {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseManager.class);
    private static final String PROPERTIES_FILE = "/database.properties";

    private static String url;
    private static String username;
    private static String password;

    static {
        try (InputStream input = DatabaseManager.class.getResourceAsStream(PROPERTIES_FILE)) {
            Properties props = new Properties();
            props.load(input);
            url = props.getProperty("db.url");
            username = props.getProperty("db.username");
            password = props.getProperty("db.password");
        } catch (IOException e) {
            throw new RuntimeException("Cannot load DB config", e);
        }
    }

    /**
     * Gets a database connection using the configured properties.
     * 
     * @return a database connection
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }
    
    /**
     * Fixes the database structure if needed.
     * Resolves the issue with the PASSWORD column being too short.
     * Creates a backup, drops the original table, recreates it with correct column sizes,
     * and restores the data.
     */
    public static void fixDatabaseStructure() {
        try (Connection conn = getConnection()) {
            try (ResultSet rs = conn.getMetaData().getColumns(null, null, "EMPLOYEE", "PASSWORD")) {
                if (rs.next()) {
                    int columnSize = rs.getInt("COLUMN_SIZE");
                    if (columnSize < 255) {
                        logger.info("Fixing PASSWORD column size from {} to 255...", columnSize);

                        try (Statement stmt = conn.createStatement()) {
                            stmt.execute("CREATE TABLE EMPLOYEE_BACKUP AS SELECT ID, FIRSTNAME, LASTNAME, USERNAME, PASSWORD, ROLE FROM EMPLOYEE");
                        }

                        try (Statement stmt = conn.createStatement()) {
                            stmt.execute("DROP TABLE EMPLOYEE");
                        }

                        try (Statement stmt = conn.createStatement()) {
                            stmt.execute(
                                "CREATE TABLE EMPLOYEE (" +
                                "ID BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                                "FIRSTNAME VARCHAR(100) NOT NULL, " +
                                "LASTNAME VARCHAR(100) NOT NULL, " +
                                "USERNAME VARCHAR(50) UNIQUE NOT NULL, " +
                                "PASSWORD VARCHAR(255) NOT NULL, " +
                                "ROLE VARCHAR(20) DEFAULT 'USER'" +
                                ")"
                            );
                        }

                        try (Statement stmt = conn.createStatement()) {
                            stmt.execute(
                                "INSERT INTO EMPLOYEE (ID, FIRSTNAME, LASTNAME, USERNAME, PASSWORD, ROLE) " +
                                "SELECT ID, FIRSTNAME, LASTNAME, USERNAME, PASSWORD, 'USER' FROM EMPLOYEE_BACKUP"
                            );
                        }

                        try (Statement stmt = conn.createStatement()) {
                            stmt.execute("UPDATE EMPLOYEE SET ROLE = 'ADMIN' WHERE USERNAME = 'admin'");
                        }

                        try (Statement stmt = conn.createStatement()) {
                            stmt.execute("DROP TABLE EMPLOYEE_BACKUP");
                        }
                        
                        logger.info("Database structure fixed successfully!");
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("Error fixing database structure: {}", e.getMessage(), e);
        }
    }
}
