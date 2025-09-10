package project.employee.controllers;
import project.employee.Repository.DatabaseEmployeeRepository;
import project.employee.model.Employee;
import project.employee.model.User;
import project.employee.utils.PasswordUtil;
import project.employee.utils.SessionContext;
import project.employee.exeptions.DatabaseConnectionException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Controller for handling user login functionality.
 * Manages authentication, password validation, and automatic password generation.
 * Provides automatic login with generated passwords based on username.
 */
public class LoginController {
    private static final Logger logger = LoggerFactory.getLogger(LoginController.class);
    
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;

    private DatabaseEmployeeRepository employeeRepository = new DatabaseEmployeeRepository();

    /**
     * Handles the login button click event.
     * Validates user credentials and redirects to appropriate dashboard.
     * 
     * @param event the action event from the login button
     */
    @FXML
    protected void onLogin(ActionEvent event) {
        String username = usernameField.getText();
        String password = passwordField.getText();
        
        Employee employee = findEmployeeByUsername(username);
        if (employee == null) {
            showAlert("Login Failed", "User with that username does not exist.");
            return;
        }
        
        if (validatePassword(employee, password)) {
            handleSuccessfulLogin(employee);
        } else {
            handleFailedLogin();
        }
    }
    
    /**
     * Finds an employee by their username.
     * 
     * @param username the username to search for
     * @return the employee if found, null otherwise
     */
    private Employee findEmployeeByUsername(String username) {
        try {
            List<Employee> employees = employeeRepository.getAllEmployees();
            return employees.stream()
                    .filter(e -> e.getUsername() != null && e.getUsername().equalsIgnoreCase(username))
                    .findFirst()
                    .orElse(null);
        } catch (DatabaseConnectionException e) {
            logger.error("Database connection error while finding employee: {}", e.getMessage());
            showAlert("Database Error", 
                "Cannot connect to database. Please check if the database server is running.\n\n" +
                "Error details: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Validates the provided password against the employee's stored password.
     * 
     * @param employee the employee to validate password for
     * @param password the password to validate
     * @return true if password is valid, false otherwise
     */
    private boolean validatePassword(Employee employee, String password) {
        String hash = PasswordUtil.hashPassword(password);
        return employee.getPassword() != null && employee.getPassword().equals(hash);
    }
    
    /**
     * Handles successful login by creating user session and opening appropriate dashboard.
     * 
     * @param employee the successfully authenticated employee
     */
    private void handleSuccessfulLogin(Employee employee) {
        User user = new User(employee.getUsername(), employee.getPassword(), employee.getRole());
        SessionContext.setCurrentUser(user);

        String fxml = employee.getRole().name().equals("ADMIN") ? "/EmployeeView.fxml" : "/UserDashboardView.fxml";

        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource(fxml));
            Scene scene = new Scene(fxmlLoader.load());

            if (!employee.getRole().name().equals("ADMIN")) {
                UserDashboardController controller = fxmlLoader.getController();
                controller.setEmployee(employee);
            }

            Stage mainStage = new Stage();
            mainStage.setTitle("Main Screen");
            mainStage.setScene(scene);
            mainStage.show();

        } catch (Exception e) {
            logger.error("Error opening main screen", e);
            showAlert("Error", "Cannot open main screen: " + e.getMessage());
            return;
        }

        Stage stage = (Stage) usernameField.getScene().getWindow();
        stage.close();
    }
    
    /**
     * Handles failed login by showing error message.
     */
    private void handleFailedLogin() {
        showAlert("Login Failed", "Wrong password. Please check your credentials and try again.");
    }
    

    /**
     * Shows an alert dialog with the specified title and message.
     * 
     * @param title the alert title
     * @param message the alert message
     */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK);
        alert.showAndWait();
    }
} 