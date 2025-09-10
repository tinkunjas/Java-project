package project.employee.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * Controller for the main menu functionality.
 * Manages navigation between different views and handles menu item actions.
 */
public class MainMenuController {
    
    private static final Logger logger = LoggerFactory.getLogger(MainMenuController.class);
    
    @FXML
    private MenuBar mainMenuBar;
    
    @FXML
    private MenuItem createEmployeeMenuItem;
    
    @FXML
    private MenuItem employeeMenuItem;
    
    @FXML
    private MenuItem hourEntryMenuItem;
    
    @FXML
    private MenuItem weeklyReportMenuItem;
    
    @FXML
    private MenuItem attendanceMenuItem;
    
    @FXML
    private MenuItem shiftMenuItem;
    
    
    @FXML
    private MenuItem timesheetMenuItem;
    
    @FXML
    private MenuItem changeLogMenuItem;
    
    @FXML
    private MenuItem logoutMenuItem;
    
    /**
     * Initializes the main menu controller.
     * Sets up event handlers for all menu items.
     */
    @FXML
    public void initialize() {
        createEmployeeMenuItem.setOnAction(e -> onCreateEmployeeView());
        employeeMenuItem.setOnAction(e -> onEmployeeView());
        hourEntryMenuItem.setOnAction(e -> onHourEntryView());
        weeklyReportMenuItem.setOnAction(e -> onWeeklyReportView());
        attendanceMenuItem.setOnAction(e -> onAttendanceView());
        timesheetMenuItem.setOnAction(e -> onTimesheetView());
        changeLogMenuItem.setOnAction(e -> onChangeLogView());
        logoutMenuItem.setOnAction(e -> onLogout());
    }
    
    /**
     * Handles the create employee menu item click event.
     * Loads the employee creation view.
     */
    @FXML
    private void onCreateEmployeeView() {
        loadView("/EmployeeCreationView.fxml", "Kreiranje Novog Zaposlenika");
    }
    
    /**
     * Handles the employee management menu item click event.
     * Loads the employee management view.
     */
    @FXML
    private void onEmployeeView() {
        loadView("/EmployeeView.fxml", "Upravljanje Zaposlenicima");
    }
    
    /**
     * Handles the hour entry menu item click event.
     * Loads the hour entry view.
     */
    @FXML
    private void onHourEntryView() {
        loadView("/HourEntryView.fxml", "Unos Radnih Sati");
    }
    
    /**
     * Handles the weekly report menu item click event.
     * Loads the weekly report view.
     */
    @FXML
    private void onWeeklyReportView() {
        loadView("/WeeklyReportView.fxml", "Tjedni Izvještaj");
    }
    
    /**
     * Handles the attendance menu item click event.
     * Loads the attendance view.
     */
    @FXML
    private void onAttendanceView() {
        loadView("/AttendanceView.fxml", "Evidencija Prisutnosti");
    }
    
    
    /**
     * Handles the timesheet menu item click event.
     * Loads the timesheet view.
     */
    @FXML
    private void onTimesheetView() {
        loadView("/HourEntryView.fxml", "Timesheet");
    }
    
    /**
     * Handles the change log menu item click event.
     * Loads the change log view.
     */
    @FXML
    private void onChangeLogView() {
        loadView("/ChangeLogView.fxml", "Povijest Promjena");
    }
    
    /**
     * Handles the logout menu item click event.
     * Navigates back to the login screen.
     */
    @FXML
    private void onLogout() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Login.fxml"));
            Parent root = loader.load();
            
            Stage stage = (Stage) mainMenuBar.getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Login");
            stage.show();
            
            logger.info("User logged out successfully");
            
        } catch (IOException e) {
            logger.error("Error loading login screen", e);
        }
    }
    
    /**
     * Loads a view by the specified FXML path and sets the window title.
     * 
     * @param fxmlPath the path to the FXML file to load
     * @param title the title to set for the window
     */
    private void loadView(String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            
            Stage stage = (Stage) mainMenuBar.getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle(title);
            stage.show();
            
            logger.info("Loaded view: {}", fxmlPath);
            
        } catch (IOException e) {
            logger.error("Error loading view: {}", fxmlPath, e);
        }
    }

} 