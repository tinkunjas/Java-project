package project.employee.model;

import project.employee.enums.Role;

/**
 * Predstavlja korisnika aplikacije s korisničkim imenom, hashiranom lozinkom i rolom.
 */
public class User {
    private String username;
    private String hashedPassword;
    private Role role;

    /**
     * Konstruktor za korisnika.
     * @param username korisničko ime
     * @param hashedPassword hashirana lozinka
     * @param role korisnička rola
     */
    public User(String username, String hashedPassword, Role role) {
        this.username = username;
        this.hashedPassword = hashedPassword;
        this.role = role;
    }

    /**
     * Dohvaća korisničko ime.
     * @return korisničko ime
     */
    public String getUsername() {
        return username;
    }

    /**
     * Postavlja korisničko ime.
     * @param username korisničko ime
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Dohvaća hashiranu lozinku.
     * @return hashirana lozinka
     */
    public String getHashedPassword() {
        return hashedPassword;
    }

    /**
     * Postavlja hashiranu lozinku.
     * @param hashedPassword hashirana lozinka
     */
    public void setHashedPassword(String hashedPassword) {
        this.hashedPassword = hashedPassword;
    }

    /**
     * Dohvaća korisničku rolu.
     * @return rola
     */
    public Role getRole() {
        return role;
    }

    /**
     * Postavlja korisničku rolu.
     * @param role rola
     */
    public void setRole(Role role) {
        this.role = role;
    }
    
    @Override
    public String toString() {
        return String.format("User{username='%s', role='%s'}", 
            username != null ? username : "null", 
            role != null ? role.name() : "null");
    }
} 