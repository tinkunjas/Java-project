package project.employee.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;

/**
 * Controller for the menu bar functionality.
 * Handles navigation between different views through menu items.
 */
public class MenuBarController {
    @FXML private MenuBar menuBar;

    /**
     * Default constructor for MenuBarController.
     */
    public MenuBarController() {}

    /**
     * Handles the show employees menu item click event.
     * Opens the employee view screen.
     * 
     * @param event the action event from the menu item
     */
    @FXML
    private void showEmployees(ActionEvent event) {
        openScreen("/EmployeeView.fxml", event);
    }

    /**
     * Handles the show reports menu item click event.
     * Opens the weekly report view screen.
     * 
     * @param event the action event from the menu item
     */
    @FXML
    private void showReports(ActionEvent event) {
        openScreen("/WeeklyReportView.fxml", event);
    }

    /**
     * Handles the logout menu item click event.
     * Opens the login screen.
     * 
     * @param event the action event from the menu item
     */
    @FXML
    private void logout(ActionEvent event) {
        openScreen("/Login.fxml", event);
    }

    /**
     * Handles the show attendance menu item click event.
     * Opens the attendance view screen.
     * 
     * @param event the action event from the menu item
     */
    @FXML
    private void showAttendance(ActionEvent event) {
        openScreen("/AttendanceView.fxml", event);
    }

    /**
     * Handles the show changes menu item click event.
     * Opens the change log view screen.
     * 
     * @param event the action event from the menu item
     */
    @FXML
    private void showChanges(ActionEvent event) {
        openScreen("/ChangeLogView.fxml", event);
    }


    /**
     * Opens a screen by loading the specified FXML file.
     * 
     * @param fxmlPath the path to the FXML file to load
     * @param event the action event that triggered the screen change
     */
    private void openScreen(String fxmlPath, ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
            Stage stage = null;
            Object source = event.getSource();
            if (source instanceof MenuItem) {
                stage = (Stage) ((MenuItem) source).getParentPopup().getOwnerWindow();
            } else if (menuBar != null && menuBar.getScene() != null) {
                stage = (Stage) menuBar.getScene().getWindow();
            }
            if (stage != null) {
                stage.setScene(new Scene(root));
                stage.show();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
} 