package project.employee.model;

/**
 * Jednostavni izračun prekovremenih sati.
 */
public final class SimpleOvertimeCalculator implements OvertimeCalculator {
    @Override
    public double calculateOvertime(int totalHours, int regularHours) {
        return Math.max(0, totalHours - regularHours);
    }
    
    public static double calculatePayWithPaid(double total, double overtime) {
        return (total - overtime) * project.employee.model.Paid.normalPay.paidAmount() + 
               overtime * project.employee.model.Paid.overtimePay.paidAmount();
    }
    
    @Override
    public String toString() {
        return "SimpleOvertimeCalculator{}";
    }
} 