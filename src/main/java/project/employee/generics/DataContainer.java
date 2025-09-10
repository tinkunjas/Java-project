package project.employee.generics;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.time.LocalDate;

/**
 * Generic data container class for managing employee-related data
 * Used for storing timesheets, attendance records, and other employee data
 * @param <T> The type of data to be stored (Employee, Timesheet, Attendance, etc.)
 */
public class DataContainer<T> {
    private List<T> data;
    private String containerName;
    private LocalDate lastUpdated;

    public DataContainer(String containerName) {
        this.containerName = containerName;
        this.data = new ArrayList<>();
        this.lastUpdated = LocalDate.now();
    }

    /**
     * Add an item to the container and update timestamp
     * @param item The item to add
     */
    public void add(T item) {
        if (item != null) {
            data.add(item);
            lastUpdated = LocalDate.now();
        }
    }

    /**
     * Remove an item from the container
     * @param item The item to remove
     * @return true if item was removed, false otherwise
     */
    public boolean remove(T item) {
        boolean removed = data.remove(item);
        if (removed) {
            lastUpdated = LocalDate.now();
        }
        return removed;
    }

    /**
     * Get all items in the container
     * @return List of all items
     */
    public List<T> getAll() {
        return new ArrayList<>(data);
    }

    /**
     * Get items that match a specific condition
     * @param predicate The condition to filter by
     * @return List of matching items
     */
    public List<T> filter(Predicate<T> predicate) {
        List<T> filtered = new ArrayList<>();
        for (T item : data) {
            if (predicate.test(item)) {
                filtered.add(item);
            }
        }
        return filtered;
    }

    /**
     * Get the size of the container
     * @return Number of items in the container
     */
    public int size() {
        return data.size();
    }

    /**
     * Check if container is empty
     * @return true if empty, false otherwise
     */
    public boolean isEmpty() {
        return data.isEmpty();
    }

    /**
     * Clear all items from the container
     */
    public void clear() {
        data.clear();
        lastUpdated = LocalDate.now();
    }

    /**
     * Get the container name
     * @return The name of this container
     */
    public String getContainerName() {
        return containerName;
    }

    /**
     * Get when the container was last updated
     * @return Last update date
     */
    public LocalDate getLastUpdated() {
        return lastUpdated;
    }

    /**
     * Check if container has been updated today
     * @return true if updated today, false otherwise
     */
    public boolean isUpdatedToday() {
        return lastUpdated.equals(LocalDate.now());
    }

    @Override
    public String toString() {
        return "DataContainer{" +
                "name='" + containerName + '\'' +
                ", size=" + data.size() +
                ", lastUpdated=" + lastUpdated +
                '}';
    }
}
