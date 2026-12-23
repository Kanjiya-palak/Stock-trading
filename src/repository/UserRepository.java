package repository;

import model.User;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserRepository {
    private List<User> users = new ArrayList<>();
    private long nextUserId = 1;

    public User save(User user){
        users.add(user);
        return user;
    }

    public Optional<User> findByUsername(String username) {
        return users.stream()
              .filter(user -> user.getUsername().equalsIgnoreCase(username))
              .findFirst();
    }
    public Optional<User> findById(long userId) {

        return users.stream()
                .filter(user -> user.getUserId() == userId)
                .findFirst();
    }

    public boolean existsByUsername(String username) {
        return findByUsername(username).isPresent();
    }


    public void update(User updatedUser) {
        for (int i = 0; i < users.size(); i++) {

            if (users.get(i).getUserId() == updatedUser.getUserId()) {
                users.set(i, updatedUser);
                return;
            }
        }

        throw new IllegalArgumentException("User not found!");
    }

    public long generateUserId() {

        return nextUserId++;
    }

    public List<User> findAll() {
        return users;
    }
}