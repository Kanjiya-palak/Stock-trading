package service;

import java.math.BigDecimal;
import model.User;
import repository.UserRepository;

public class AuthService {

    private final UserRepository userRepository;
    
    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // register
    public User register(String username, String password) {
        username = username.trim();

        if (username.isEmpty()) {
            throw new IllegalArgumentException(
                    "Username cannot be empty.");
        }
    
        if (password.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters.");
        }
   
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException(
                    "Username already exists.");
        }

        User user = new User(
            userRepository.generateUserId(),
            username,
            password,
            BigDecimal.ZERO
        );
        
        return userRepository.save(user);
    }

    // login
    public User login(String username,  String password) {
        username = username.trim();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid username or password."));

        if (!user.getPassword().equals(password)) {
            throw new IllegalArgumentException(
                    "Invalid username or password.");
        }

        return user;
    }
}