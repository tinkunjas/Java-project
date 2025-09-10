package project.employee.utils;

import project.employee.model.User;

/**
 * Utility class for managing user session context.
 * Provides static methods to store and retrieve the currently logged-in user
 * throughout the application session.
 */
public class SessionContext {
    private static User currentUser;
    
    /**
     * Sets the currently logged-in user.
     * 
     * @param user the user to set as current user
     */
    public static void setCurrentUser(User user) { 
        currentUser = user; 
    }
    
    /**
     * Gets the currently logged-in user.
     * 
     * @return the current user, or null if no user is logged in
     */
    public static User getCurrentUser() { 
        return currentUser; 
    }
    
    /**
     * Clears the current user session.
     * Sets the current user to null.
     */
    public static void clear() { 
        currentUser = null; 
    }
} 