package project.employee.controllers;

import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.collections.FXCollections;
import project.employee.model.Employee;
import project.employee.enums.Role;
import project.employee.Repository.DatabaseEmployeeRepository;
import project.employee.utils.PasswordUtil;

import java.util.Optional;

/**
 * Manages dialogs for employee operations (add, edit).
 * Separates dialog logic from main controller for better code organization.
 */
public class EmployeeDialogManager {
    
    private final DatabaseEmployeeRepository employeeRepository = new DatabaseEmployeeRepository();
    
    /**
     * Creates and shows a dialog for adding a new employee.
     * 
     * @return Optional containing the new employee if created successfully
     */
    public Optional<Employee> showAddEmployeeDialog() {
        Dialog<Employee> dialog = new Dialog<>();
        dialog.setTitle("Add Employee");
        dialog.setHeaderText("Enter employee data");
        
        ButtonType okButtonType = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okButtonType, ButtonType.CANCEL);
        
        GridPane grid = createEmployeeFormGrid();
        dialog.getDialogPane().setContent(grid);

        TextField nameField = (TextField) grid.getChildren().get(1);
        TextField lastNameField = (TextField) grid.getChildren().get(3);
        TextField usernameField = (TextField) grid.getChildren().get(5);
        PasswordField passwordField = (PasswordField) grid.getChildren().get(7);
        ComboBox<Role> roleBox = (ComboBox<Role>) grid.getChildren().get(9);
        
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == okButtonType) {
                return createEmployeeFromForm(nameField, lastNameField, usernameField, passwordField, roleBox);
            }
            return null;
        });
        
        return dialog.showAndWait();
    }
    
    /**
     * Creates and shows a dialog for editing an existing employee.
     * 
     * @param selected the employee to edit
     * @return Optional containing the updated employee if edited successfully
     */
    public Optional<Employee> showEditEmployeeDialog(Employee selected) {
        Dialog<Employee> dialog = new Dialog<>();
        dialog.setTitle("Edit Employee");
        dialog.setHeaderText("Edit employee data");
        
        ButtonType okButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okButtonType, ButtonType.CANCEL);
        
        GridPane grid = createEmployeeFormGrid();

        TextField nameField = (TextField) grid.getChildren().get(1);
        TextField lastNameField = (TextField) grid.getChildren().get(3);
        TextField usernameField = (TextField) grid.getChildren().get(5);
        PasswordField passwordField = (PasswordField) grid.getChildren().get(7);
        ComboBox<Role> roleBox = (ComboBox<Role>) grid.getChildren().get(9);
        
        nameField.setText(selected.getFirstName());
        lastNameField.setText(selected.getLastName());
        usernameField.setText(selected.getUsername());
        roleBox.setValue(selected.getRole());
        
        dialog.getDialogPane().setContent(grid);
        
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == okButtonType) {
                return updateEmployeeFromForm(selected, nameField, lastNameField, usernameField, passwordField, roleBox);
            }
            return null;
        });
        
        return dialog.showAndWait();
    }
    
    /**
     * Creates the form grid for employee data entry.
     * 
     * @return the configured GridPane
     */
    private GridPane createEmployeeFormGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        
        TextField nameField = new TextField();
        nameField.setPromptText("First Name");
        
        TextField lastNameField = new TextField();
        lastNameField.setPromptText("Last Name");
        
        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        
        ComboBox<Role> roleBox = new ComboBox<>(FXCollections.observableArrayList(Role.values()));
        roleBox.setPromptText("Role");
        
        grid.add(new Label("First Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Last Name:"), 0, 1);
        grid.add(lastNameField, 1, 1);
        grid.add(new Label("Username:"), 0, 2);
        grid.add(usernameField, 1, 2);
        grid.add(new Label("Password:"), 0, 3);
        grid.add(passwordField, 1, 3);
        grid.add(new Label("Role:"), 0, 4);
        grid.add(roleBox, 1, 4);
        
        return grid;
    }
    
    /**
     * Creates a new employee from form data.
     * 
     * @param nameField the first name field
     * @param lastNameField the last name field
     * @param usernameField the username field
     * @param passwordField the password field
     * @param roleBox the role combo box
     * @return the created employee or null if validation fails
     */
    private Employee createEmployeeFromForm(TextField nameField, TextField lastNameField, 
                                          TextField usernameField, PasswordField passwordField, 
                                          ComboBox<Role> roleBox) {
        String name = nameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();
        Role role = roleBox.getValue();
        
        if (!name.isEmpty() && !lastName.isEmpty() && !username.isEmpty() && !password.isEmpty() && role != null) {
            Employee emp = new Employee();
            try {
                emp.setId(employeeRepository.getNextEmployeeId());
            } catch (Exception e) {
                emp.setId(System.currentTimeMillis());
            }
            emp.setFirstName(name);
            emp.setLastName(lastName);
            emp.setUsername(username);
            emp.setPassword(PasswordUtil.hashPassword(password));
            emp.setRole(role);
            return emp;
        }
        return null;
    }
    
    /**
     * Updates an existing employee from form data.
     * 
     * @param selected the employee to update
     * @param nameField the first name field
     * @param lastNameField the last name field
     * @param usernameField the username field
     * @param roleBox the role combo box
     * @return the updated employee or null if validation fails
     */
    private Employee updateEmployeeFromForm(Employee selected, TextField nameField, 
                                          TextField lastNameField, TextField usernameField, 
                                          PasswordField passwordField, ComboBox<Role> roleBox) {
        String name = nameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();
        Role role = roleBox.getValue();
        
        if (!name.isEmpty() && !lastName.isEmpty() && !username.isEmpty() && role != null) {
            selected.setFirstName(name);
            selected.setLastName(lastName);
            selected.setUsername(username);
            selected.setRole(role);

            if (!password.isEmpty()) {
                selected.setPassword(PasswordUtil.hashPassword(password));
            }
            
            return selected;
        }
        return null;
    }
}
