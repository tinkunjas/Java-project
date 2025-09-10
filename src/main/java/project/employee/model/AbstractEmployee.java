package project.employee.model;

public abstract class AbstractEmployee {
    private long id;
    private String firstname;
    private String lastName;

    protected AbstractEmployee(long id, String firstname, String lastName) {
        this.id = id;
        this.firstname = firstname;
        this.lastName = lastName;
    }

    protected AbstractEmployee() {
    }

    public long getId() {
        return id;
    }
    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return firstname;
    }
    public void setName(String name) {
        this.firstname = name;
    }

    public String getLastName() {
        return lastName;
    }
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    
    @Override
    public String toString() {
        return String.format("AbstractEmployee{id=%d, firstname='%s', lastName='%s'}", 
            id, 
            firstname != null ? firstname : "null", 
            lastName != null ? lastName : "null");
    }
}
