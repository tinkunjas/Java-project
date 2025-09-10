package project.employee.utils;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.util.Optional;

/**
 * Utility class for displaying confirmation dialogs.
 * Provides a simple way to show confirmation dialogs with Yes/No options.
 */
public class ConfirmationUtil {
    
    /**
     * Shows a confirmation dialog with the specified message.
     * 
     * @param message the message to display in the confirmation dialog
     * @return true if user clicks "Da" (Yes), false if user clicks "Ne" (No)
     */
    public static boolean showConfirmation(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Potvrda");
        alert.setHeaderText(null);
        alert.setContentText(message);

        ButtonType yesButton = new ButtonType("Da");
        ButtonType noButton = new ButtonType("Ne");
        alert.getButtonTypes().setAll(yesButton, noButton);

        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == yesButton;
    }
} 