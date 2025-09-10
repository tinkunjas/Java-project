package project.employee.controllers;

import project.employee.generics.KeyValuePair;
import project.employee.generics.DataContainer;
import project.employee.model.Employee;
import project.employee.enums.Role;
import project.employee.exeptions.DatabaseConnectionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;

/**
 * Controller for employee-related operations.
 * Manages employee CRUD operations, search functionality, and data validation.
 * Demonstrates collections with lambdas and exception handling.
 */
public class EmployeeController {
    private static final Logger logger = LoggerFactory.getLogger(EmployeeController.class);
    
    @FXML private TableView<Employee> employeeTable;
    @FXML private TableColumn<Employee, Long> colId;
    @FXML private TableColumn<Employee, String> colName;
    @FXML private TableColumn<Employee, String> colLastName;
    @FXML private TableColumn<Employee, String> colUsername;
    @FXML private TableColumn<Employee, String> colRole;
    @FXML private TextField searchField;
    @FXML private ComboBox<Role> roleFilter;

    private ObservableList<Employee> data = javafx.collections.FXCollections.observableArrayList();
    private final DataContainer<Employee> employeeContainer = new DataContainer<>("Employee Data Container");
    
    private final EmployeeBusinessLogic businessLogic = new EmployeeBusinessLogic();
    private final EmployeeDialogManager dialogManager = new EmployeeDialogManager();
    
    /**
     * Default constructor for EmployeeController.
     */
    public EmployeeController() {}
    
    /**
     * Initializes the employee table and sets up cell value factories.
     * Called automatically by JavaFX when the FXML is loaded.
     */
    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        colLastName.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        colRole.setCellValueFactory(new PropertyValueFactory<>("roleString"));
        employeeTable.setItems(data);

        roleFilter.getItems().addAll(Role.values());
        roleFilter.getItems().add(0, null);
        
        refreshTable();
    }

    /**
     * Refreshes the employee table by loading all employees from the database.
     * Updates summary labels with employee statistics.
     */
    @FXML
    private void refreshTable() {
        data.clear();
        employeeContainer.clear();
        try {
            List<Employee> employees = businessLogic.getAllEmployees();
            for (Employee emp : employees) {
                employeeContainer.add(emp);
            }
            data.addAll(employees);
            updateSummaryLabels(employees);
        } catch (DatabaseConnectionException e) {
            showError("Database connection error: " + e.getMessage());
        } catch (Exception e) {
            showError("Error loading employees: " + e.getMessage());
        }
    }
    
    /**
     * Handles the search functionality for employees.
     * Filters the employee list based on the search query and role filter.
     */
    @FXML
    private void onSearch() {
        String query = searchField.getText().toLowerCase();
        Role selectedRole = roleFilter.getValue();
        
        List<Employee> filtered = employeeContainer.filter(emp -> {
            boolean matchesSearch = query.isEmpty() || 
                emp.getFirstName().toLowerCase().contains(query) || 
                emp.getLastName().toLowerCase().contains(query) ||
                emp.getUsername().toLowerCase().contains(query) ||
                String.valueOf(emp.getId()).contains(query);
                
            boolean matchesRole = selectedRole == null || emp.getRole() == selectedRole;
            
            return matchesSearch && matchesRole;
        });
        
        data.clear();
        data.addAll(filtered);
        
        logger.info("Employee search performed - Query: '{}', Role: {}, Results: {}", 
                   query, selectedRole, filtered.size());
    }
    
    /**
     * Clears all filters and shows all employees.
     */
    @FXML
    private void onClear() {
        searchField.clear();
        roleFilter.setValue(null);
        refreshTable();
        logger.info("Employee filters cleared");
    }
    
    /**
     * Updates summary labels with employee statistics.
     * Uses KeyValuePair for storing employee statistics.
     * 
     * @param employees the list of employees to calculate statistics for
     */
    private void updateSummaryLabels(List<Employee> employees) {
        int totalEmployees = employees.size();
        long adminCount = employees.stream().filter(e -> e.getRole() == Role.ADMIN).count();
        long userCount = employees.stream().filter(e -> e.getRole() == Role.USER).count();

        KeyValuePair<String, Integer> totalEmployeesPair = new KeyValuePair<>("totalEmployees", totalEmployees);
        KeyValuePair<String, Integer> adminCountPair = new KeyValuePair<>("adminCount", (int) adminCount);
        KeyValuePair<String, Integer> userCountPair = new KeyValuePair<>("userCount", (int) userCount);

        try {
            javafx.scene.control.Label lblTotalEmployees = (javafx.scene.control.Label) employeeTable.getScene().lookup("#lblTotalEmployees");
            javafx.scene.control.Label lblAdmins = (javafx.scene.control.Label) employeeTable.getScene().lookup("#lblAdmins");
            javafx.scene.control.Label lblUsers = (javafx.scene.control.Label) employeeTable.getScene().lookup("#lblUsers");
            
            if (lblTotalEmployees != null) lblTotalEmployees.setText(String.valueOf(totalEmployeesPair.getValue()));
            if (lblAdmins != null) lblAdmins.setText(String.valueOf(adminCountPair.getValue()));
            if (lblUsers != null) lblUsers.setText(String.valueOf(userCountPair.getValue()));
        } catch (Exception e) {
            logger.debug("Labels not found in current view: {}", e.getMessage());
        }
    }

    /**
     * Handles the add employee button click event.
     * Opens a dialog to create a new employee record.
     */
    @FXML
    private void onAdd() {
        if (!project.employee.utils.ConfirmationUtil.showConfirmation("Do you want to add an employee?")) return;
        
        dialogManager.showAddEmployeeDialog().ifPresent(emp -> {
            try {
                businessLogic.addEmployee(emp);
                refreshTable();
                showSuccess("Employee successfully added!");
            } catch (Exception e) {
                showError("Error adding employee: " + e.getMessage());
            }
        });
    }

    /**
     * Handles the edit employee button click event.
     * Opens a dialog to edit the selected employee record.
     */
    @FXML
    private void onEdit() {
        if (!project.employee.utils.ConfirmationUtil.showConfirmation("Do you want to edit the employee?")) return;
        Employee selected = employeeTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        
        dialogManager.showEditEmployeeDialog(selected).ifPresent(emp -> {
            try {
                businessLogic.updateEmployee(emp);
                refreshTable();
                showSuccess("Employee successfully updated!");
            } catch (Exception e) {
                showError("Error updating employee: " + e.getMessage());
            }
        });
    }

    /**
     * Handles the delete employee button click event.
     * Shows confirmation dialog and deletes the selected employee.
     */
    @FXML
    private void onDelete() {
        if (!project.employee.utils.ConfirmationUtil.showConfirmation("Do you want to delete the employee?")) return;
        Employee selected = employeeTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Delete employee?", ButtonType.YES, ButtonType.NO);
        alert.setHeaderText(null);
        alert.showAndWait();
        if (alert.getResult() == ButtonType.YES) {
            try {
                businessLogic.deleteEmployee(selected.getId());
                refreshTable();
            } catch (Exception e) {
                showError("Error deleting employee: " + e.getMessage());
            }
        }
    }

    /**
     * Shows an error alert dialog with the specified message.
     * 
     * @param msg the error message to display
     */
    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        alert.showAndWait();
    }
    
    /**
     * Shows a success alert dialog with the specified message.
     * 
     * @param msg the success message to display
     */
    private void showSuccess(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        alert.showAndWait();
    }
    

} 