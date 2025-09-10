package project.employee.model;

/**
 * Sealed interface za izračun prekovremenih sati.
 */
public abstract sealed interface OvertimeCalculator permits SimpleOvertimeCalculator {
    double calculateOvertime(int totalHours, int regularHours);
} 