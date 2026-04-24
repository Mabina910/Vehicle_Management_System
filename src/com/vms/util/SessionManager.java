package com.vms.util;

import com.vms.model.User;

/**
 * SessionManager - Holds the currently logged-in user session
 * Simple singleton to share session state across GUI panels
 */
public class SessionManager {
    private static SessionManager instance;
    private User currentUser;

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public boolean isAdmin() {
        return currentUser != null && "Admin".equals(currentUser.getRole());
    }

    public boolean isDriver() {
        return currentUser != null && "Driver".equals(currentUser.getRole());
    }

    public boolean isPassenger() {
        return currentUser != null && "Passenger".equals(currentUser.getRole());
    }

    public void logout() {
        currentUser = null;
    }
}
