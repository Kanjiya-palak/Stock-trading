package session;

import model.User;
public class SessionManager {
    
    private static SessionManager instance;
    private User currentUser;
    private SessionManager() {

    }
    public static SessionManager getInstance() {

        if (instance == null) {
            instance = new SessionManager();
        }

        return instance;
    }

    public void login(User user) {

        if (user == null) {
            throw new IllegalArgumentException(
                    "User cannot be null.");
        }

        this.currentUser = user;
    }

    public void logout() {

        this.currentUser = null;
    }

    public boolean isLoggedIn() {

        return currentUser != null;
    }

    public User getCurrentUser() {

        if (currentUser == null) {
            throw new IllegalStateException(
                    "No user is currently logged in.");
        }

        return currentUser;
    }
}
