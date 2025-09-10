package project.employee.controllers;

import project.employee.Repository.DatabaseEmployeeRepository;
import project.employee.enums.Role;
import project.employee.model.Employee;
import project.employee.exeptions.ValidationException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * Controller for employee creation functionality.
 * Manages the process of creating new employees with validation and form handling.
 * Provides interface for administrators to add new employees to the system.
 */
public class EmployeeCreationController {
    
    private static final Logger logger = LoggerFactory.getLogger(EmployeeCreationController.class);
    private static final String ERROR_TITLE = "Error";
    
    @FXML
    private TextField txtEmployeeId;
    
    @FXML
    private TextField txtFirstName;
    
    @FXML
    private TextField txtLastName;
    
    @FXML
    private ComboBox<Role> cmbRole;
    
    @FXML
    private Button btnCreateEmployee;
    
    @FXML
    private Button btnBackToMenu;
    
    @FXML
    private Button btnLogout;
    
    @FXML
    private Label lblStatus;
    
    private final DatabaseEmployeeRepository employeeRepository = new DatabaseEmployeeRepository();
    
    /**
     * Initializes the employee creation controller.
     * Sets up the role combo box, generates the next employee ID, and configures button actions.
     */
    @FXML
    public void initialize() {
        ObservableList<Role> roles = FXCollections.observableArrayList(Role.values());
        cmbRole.setItems(roles);
        generateNextEmployeeId();
        btnCreateEmployee.setOnAction(e -> createEmployee());
        btnBackToMenu.setOnAction(e -> backToMenu());
        btnLogout.setOnAction(e -> logout());
    }
    
    /**
     * Generates the next available employee ID and sets it in the ID field.
     * Handles exceptions by setting a default ID of "1".
     */
    private void generateNextEmployeeId() {
        try {
            long nextId = employeeRepository.getNextEmployeeId();
            txtEmployeeId.setText(String.valueOf(nextId));
        } catch (Exception e) {
            logger.error("Error generating next employee ID", e);
            showAlert(ERROR_TITLE, "Error generating employee ID", Alert.AlertType.ERROR);
            txtEmployeeId.setText("1");
        }
    }
    
    /**
     * Creates a new employee based on the form data.
     * Validates input fields and adds the employee to the database.
     */
    private void createEmployee() {
        try {
            if (txtFirstName.getText().trim().isEmpty()) {
                throw new ValidationException("First name cannot be empty", "firstName", txtFirstName.getText());
            }

            if (txtLastName.getText().trim().isEmpty()) {
                throw new ValidationException("Last name cannot be empty", "lastName", txtLastName.getText());
            }

            if (cmbRole.getValue() == null) {
                throw new ValidationException("Role must be selected", "role", cmbRole.getValue());
            }

            Employee employee = new Employee();
            employee.setId(Long.parseLong(txtEmployeeId.getText()));
            employee.setFirstName(txtFirstName.getText().trim());
            employee.setLastName(txtLastName.getText().trim());
            employee.setRole(cmbRole.getValue());

            employeeRepository.addEmployee(employee);

            lblStatus.setText("Zaposlenik uspješno kreiran!");
            lblStatus.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");

            clearForm();
            generateNextEmployeeId();
            
            logger.info("Employee created successfully: {}", employee.getFirstName() + " " + employee.getLastName());
            
        } catch (ValidationException e) {
            logger.error("Validation error in employee creation: {}", e.getMessage());
            showAlert(ERROR_TITLE, e.getMessage(), Alert.AlertType.ERROR);
        } catch (NumberFormatException e) {
            logger.error("Invalid employee ID format", e);
            showAlert(ERROR_TITLE, "Invalid employee ID format", Alert.AlertType.ERROR);
        }
    }
    
    /**
     * Clears all form fields and resets the status label.
     */
    private void clearForm() {
        txtFirstName.clear();
        txtLastName.clear();
        cmbRole.setValue(null);
        lblStatus.setText("");
    }
    
    /**
     * Navigates back to the employee overview menu.
     * Loads the EmployeeView.fxml screen.
     */
    private void backToMenu() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/EmployeeView.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) btnBackToMenu.getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Pregled zaposlenika");
            stage.show();
        } catch (IOException e) {
            logger.error("Error loading employee view", e);
            showAlert(ERROR_TITLE, "Error loading employee overview", Alert.AlertType.ERROR);
        }
    }
    
    /**
     * Handles the logout functionality.
     * Navigates back to the login screen.
     */
    private void logout() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Login.fxml"));
            Parent root = loader.load();
            
            Stage stage = (Stage) btnLogout.getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Login");
            stage.show();
            
        } catch (IOException e) {
            logger.error("Error loading login screen", e);
            showAlert(ERROR_TITLE, "Error during logout", Alert.AlertType.ERROR);
        }
    }
    
    /**
     * Shows an alert dialog with the specified title, content, and type.
     * 
     * @param title the title of the alert
     * @param content the content message
     * @param alertType the type of alert (ERROR, WARNING, INFORMATION)
     */
    private void showAlert(String title, String content, Alert.AlertType alertType) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
} 