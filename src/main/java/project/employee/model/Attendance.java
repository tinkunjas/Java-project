package project.employee.model;

import project.employee.enums.AttendanceType;

import java.time.LocalDate;

/**
 * Model klase za evidenciju prisutnosti zaposlenika.
 */
public class Attendance {
    private Long id;
    private Long employeeId;
    private LocalDate date;
    private AttendanceType attendanceType;
    private Double hours;
    private String type;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public AttendanceType getAttendanceType() {
        return attendanceType;
    }

    public void setAttendanceType(AttendanceType attendanceType) {
        this.attendanceType = attendanceType;
    }

    public String getType() {
        if (attendanceType != null) {
            return attendanceType.name();
        } else if (type != null && !type.isEmpty()) {
            return type;
        } else {
            return "NEPOZNATO";
        }
    }

    public void setType(String type) {
        if (type != null) {
            try {
                this.attendanceType = project.employee.enums.AttendanceType.valueOf(type);
            } catch (Exception e) {
                this.attendanceType = null;
            }
        } else {
            this.attendanceType = null;
        }
    }

    public Double getHours() {
        return hours;
    }
    
    public void setHours(Double hours) {
        this.hours = hours;
    }

    public Attendance(Long id, Long employeeId, LocalDate date, AttendanceType attendanceType) {
        this.id = id;
        this.employeeId = employeeId;
        this.date = date;
        this.attendanceType = attendanceType;
    }

    public Attendance(Long id, Long employeeId, LocalDate date, Double hours, String type) {
        this.id = id;
        this.employeeId = employeeId;
        this.date = date;
        this.hours = hours;
        this.type = type;
    }

    /**
     * Builder za Attendance entitet.
     */
    public static class Builder {
        private Long id;
        private Long employeeId;
        private LocalDate date;
        private AttendanceType attendanceType;

        public Builder(Long id) {
            this.id = id;
        }

        public Builder withEmployeeId(Long employeeId) {
            this.employeeId = employeeId;
            return this;
        }

        public Builder withDate(LocalDate date) {
            this.date = date;
            return this;
        }

        public Builder withAttendanceType(AttendanceType attendanceType) {
            this.attendanceType = attendanceType;
            return this;
        }

        public Attendance build() {
            return new Attendance(id, employeeId, date, attendanceType);
        }
    }
    
    @Override
    public String toString() {
        return String.format("Attendance{id=%d, employeeId=%d, date=%s, hours=%.1f, type='%s'}", 
            id != null ? id : 0, 
            employeeId != null ? employeeId : 0, 
            date != null ? date.toString() : "null", 
            hours != null ? hours : 0.0, 
            getType());
    }
}