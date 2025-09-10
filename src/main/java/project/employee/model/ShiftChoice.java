package project.employee.model;

import project.employee.enums.ShiftType;

/**
 * Sealed interface for shift management.
 * Defines the contract for classes that handle work shift operations.
 * Currently only permits Timesheet class to implement this interface.
 */
public sealed interface ShiftChoice permits Timesheet{
    ShiftType shift();
}
