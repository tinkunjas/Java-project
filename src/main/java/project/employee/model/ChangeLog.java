package project.employee.model;

import project.employee.enums.Role;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Model class representing a change log entry.
 * Tracks modifications to entities in the system for audit purposes.
 * Implements Serializable for persistence and data transfer.
 */
public class ChangeLog implements Serializable {
    private String entity;
    private String field;
    private String oldValue;
    private String newValue;
    private Role role;
    private LocalDateTime changedAt;
    private long id;

    public ChangeLog(String entity, String field, String oldValue, String newValue, Role role, LocalDateTime changedAt) {
        this.entity = entity;
        this.field = field;
        this.oldValue = oldValue;
        this.newValue = newValue;
        this.role = role;
        this.changedAt = changedAt;
    }

    public ChangeLog(long id, String entity, String field, String oldValue, String newValue, String role, java.time.LocalDateTime changedAt) {
        this.id = id;
        this.entity = entity;
        this.field = field;
        this.oldValue = oldValue;
        this.newValue = newValue;
        this.role = Role.valueOf(role);
        this.changedAt = changedAt;
    }

    public String getEntity() { return entity; }
    public String getField() { return field; }
    public String getOldValue() { return oldValue; }
    public String getNewValue() { return newValue; }
    public Role getRole() { return role; }
    public LocalDateTime getChangedAt() { return changedAt; }
    
    @Override
    public String toString() {
        return String.format("ChangeLog{id=%d, entity='%s', field='%s', oldValue='%s', newValue='%s', role='%s', changedAt=%s}", 
            id, 
            entity != null ? entity : "null", 
            field != null ? field : "null", 
            oldValue != null ? oldValue : "null", 
            newValue != null ? newValue : "null", 
            role != null ? role.name() : "null", 
            changedAt != null ? changedAt.toString() : "null");
    }
} 