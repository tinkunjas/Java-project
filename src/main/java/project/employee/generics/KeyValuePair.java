package project.employee.generics;

import java.util.Objects;
import java.time.LocalDate;

/**
 * Generic key-value pair class for employee data relationships
 * Used for mapping employee IDs to timesheets, dates to attendance, etc.
 * @param <K> The type of the key (Employee ID, Date, etc.)
 * @param <V> The type of the value (Timesheet, Attendance, etc.)
 */
public class KeyValuePair<K, V> {
    private K key;
    private V value;
    private LocalDate createdDate;

    public KeyValuePair(K key, V value) {
        this.key = key;
        this.value = value;
        this.createdDate = LocalDate.now();
    }

    /**
     * Get the key
     * @return The key
     */
    public K getKey() {
        return key;
    }

    /**
     * Set the key
     * @param key The new key
     */
    public void setKey(K key) {
        this.key = key;
    }

    /**
     * Get the value
     * @return The value
     */
    public V getValue() {
        return value;
    }

    /**
     * Set the value
     * @param value The new value
     */
    public void setValue(V value) {
        this.value = value;
    }

    /**
     * Update both key and value
     * @param key The new key
     * @param value The new value
     */
    public void update(K key, V value) {
        this.key = key;
        this.value = value;
    }

    /**
     * Check if the key matches a given key
     * @param otherKey The key to compare with
     * @return true if keys match, false otherwise
     */
    public boolean hasKey(K otherKey) {
        return Objects.equals(this.key, otherKey);
    }

    /**
     * Check if the value matches a given value
     * @param otherValue The value to compare with
     * @return true if values match, false otherwise
     */
    public boolean hasValue(V otherValue) {
        return Objects.equals(this.value, otherValue);
    }

    /**
     * Check if this pair is empty (both key and value are null)
     * @return true if both key and value are null, false otherwise
     */
    public boolean isEmpty() {
        return key == null && value == null;
    }

    /**
     * Get the creation date of this pair
     * @return The date when this pair was created
     */
    public LocalDate getCreatedDate() {
        return createdDate;
    }

    /**
     * Check if this pair was created today
     * @return true if created today, false otherwise
     */
    public boolean isCreatedToday() {
        return createdDate.equals(LocalDate.now());
    }

    /**
     * Create a new KeyValuePair with swapped key and value
     * @return A new KeyValuePair with key and value swapped
     */
    public KeyValuePair<V, K> swap() {
        return new KeyValuePair<>(this.value, this.key);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        KeyValuePair<?, ?> that = (KeyValuePair<?, ?>) obj;
        return Objects.equals(key, that.key) && Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(key, value);
    }

    @Override
    public String toString() {
        return "KeyValuePair{" +
                "key=" + key +
                ", value=" + value +
                ", created=" + createdDate +
                '}';
    }
}
