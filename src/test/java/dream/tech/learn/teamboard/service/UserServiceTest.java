package dream.tech.learn.teamboard.service;

import dream.tech.learn.teamboard.domain.Role;
import dream.tech.learn.teamboard.domain.User;
import dream.tech.learn.teamboard.repository.UserRepository;
import jakarta.security.enterprise.identitystore.Pbkdf2PasswordHash;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    UserRepository users;

    @Mock
    Pbkdf2PasswordHash passwordHash;

    private UserService service;

    @BeforeEach
    void setUp() {
        service = new UserService();
        service.users = users;
        service.passwordHash = passwordHash;
    }

    @Test
    void createStoresAHashNotThePassword() {
        when(users.findByUsername("dora")).thenReturn(Optional.empty());
        when(users.findByEmail("dora@example.com")).thenReturn(Optional.empty());
        when(passwordHash.generate("secret123".toCharArray())).thenReturn("PBKDF2WithHmacSHA256:2048:salt:hash");
        when(users.insert(any(User.class))).thenAnswer(call -> call.getArgument(0));

        User created = service.create(newUser("dora", " Dora@Example.com "), "secret123");

        assertEquals("PBKDF2WithHmacSHA256:2048:salt:hash", created.getPasswordHash());
        assertEquals("dora@example.com", created.getEmail(), "email is trimmed and lower-cased");
        assertTrue(created.isActive());
    }

    @Test
    void createRejectsATakenUsername() {
        when(users.findByUsername("alice")).thenReturn(Optional.of(new User()));
        when(users.findByEmail("new@example.com")).thenReturn(Optional.empty());

        DuplicateUserException e = assertThrows(DuplicateUserException.class,
                () -> service.create(newUser("alice", "new@example.com"), "secret123"));

        assertTrue(e.isUsernameTaken());
        assertFalse(e.isEmailTaken());
        verify(users, never()).insert(any());
    }

    @Test
    void createReportsBothFieldsWhenBothAreTaken() {
        when(users.findByUsername("alice")).thenReturn(Optional.of(new User()));
        when(users.findByEmail("alice@example.com")).thenReturn(Optional.of(new User()));

        DuplicateUserException e = assertThrows(DuplicateUserException.class,
                () -> service.create(newUser("alice", "alice@example.com"), "secret123"));

        assertTrue(e.isUsernameTaken());
        assertTrue(e.isEmailTaken());
    }

    private static User newUser(String username, String email) {
        User u = new User();
        u.setUsername(username);
        u.setDisplayName("Someone");
        u.setEmail(email);
        u.setRole(Role.MEMBER);
        return u;
    }
}
