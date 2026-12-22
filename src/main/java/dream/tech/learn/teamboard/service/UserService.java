package dream.tech.learn.teamboard.service;

import dream.tech.learn.teamboard.domain.User;
import dream.tech.learn.teamboard.repository.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.security.enterprise.identitystore.Pbkdf2PasswordHash;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

@ApplicationScoped
public class UserService {

    @Inject
    UserRepository users;

    /** Jakarta Security's PBKDF2 hasher: the database identity store verifies with the same algorithm. */
    @Inject
    Pbkdf2PasswordHash passwordHash;

    public Optional<User> findById(Long id) {
        return users.findById(id);
    }

    public Optional<User> findByUsername(String username) {
        return users.findByUsername(username);
    }

    /** Users who can be assigned issues, by display name. */
    public List<User> activeUsers() {
        return users.findByActive(true);
    }

    /** USER-1. */
    public List<User> allUsers() {
        return users.findAllOrderedByUsername();
    }

    /**
     * USER-2: creates an active user with a hashed initial password. The email is stored in lower
     * case so uniqueness ignores case. The database unique constraints are the final guard
     * against two admins creating the same user at once.
     */
    @Transactional
    public User create(User user, String initialPassword) {
        user.setUsername(user.getUsername().trim());
        user.setEmail(user.getEmail().trim().toLowerCase(Locale.ROOT));

        boolean usernameTaken = users.findByUsername(user.getUsername()).isPresent();
        boolean emailTaken = users.findByEmail(user.getEmail()).isPresent();
        if (usernameTaken || emailTaken) {
            throw new DuplicateUserException(usernameTaken, emailTaken);
        }

        user.setPasswordHash(passwordHash.generate(initialPassword.toCharArray()));
        user.setActive(true);
        return users.insert(user);
    }
}
