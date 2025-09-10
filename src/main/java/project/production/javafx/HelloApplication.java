package project.production.javafx;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import project.employee.model.Employee;
import project.employee.utils.TimesheetReminderThread;
import project.employee.database.DatabaseManager;
import project.employee.Repository.DatabaseEmployeeRepository;
import project.employee.exeptions.DatabaseConnectionException;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main application class for the Employee Management System.
 * Initializes the JavaFX application, sets up database connections,
 * and starts background threads for system monitoring.
 */
public class HelloApplication extends Application {
    private static final Logger logger = LoggerFactory.getLogger(HelloApplication.class);
    private TimesheetReminderThread reminderThread;

    /**
     * Starts the JavaFX application.
     * Initializes database structure, starts background threads, and loads the login screen.
     * 
     * @param stage the primary stage for the application
     * @throws Exception if initialization fails
     */
    @Override
    public void start(Stage stage) throws Exception {
        try {
            DatabaseManager.fixDatabaseStructure();
            
            DatabaseEmployeeRepository repo = new DatabaseEmployeeRepository();
            List<Employee> employees = repo.getAllEmployees();
            reminderThread = new TimesheetReminderThread(employees);
            reminderThread.start();
        } catch (DatabaseConnectionException e) {
            logger.warn("Database connection error during startup - application will continue without background services: {}", e.getMessage());
        } catch (Exception e) {
            logger.warn("Unexpected error during startup - application will continue: {}", e.getMessage());
        }
        
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/Login.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 400, 300);
        stage.setTitle("Prijava");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Stops the application and cleans up resources.
     * Stops the background reminder thread before shutting down.
     * 
     * @throws Exception if cleanup fails
     */
    @Override
    public void stop() throws Exception {
        if (reminderThread != null) {
            reminderThread.stopReminder();
        }
        super.stop();
    }

    /**
     * Main method to launch the JavaFX application.
     * 
     * @param args command line arguments
     */
    public static void main(String[] args) {
        launch();
    }
}