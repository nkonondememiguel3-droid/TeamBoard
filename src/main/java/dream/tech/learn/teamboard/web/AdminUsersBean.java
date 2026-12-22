package dream.tech.learn.teamboard.web;

import dream.tech.learn.teamboard.domain.Role;
import dream.tech.learn.teamboard.domain.User;
import dream.tech.learn.teamboard.service.DuplicateUserException;
import dream.tech.learn.teamboard.service.UserService;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.io.Serializable;
import java.util.List;

/**
 * USER-1 and USER-2: /admin/users.xhtml. Only admins reach it (web.xml constrains /admin/*).
 *
 * The form binds straight to a new User entity, so the entity's constraints validate each field.
 * The initial password is not an entity field, so its constraint lives here, on the bean property;
 * Faces validates bean properties the same way.
 */
@Named
@ViewScoped
public class AdminUsersBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    UserService userService;

    private User newUser = new User();

    @NotBlank(message = "Initial password is required")
    @Size(min = 8, max = 100, message = "Password must be 8–100 characters")
    private String initialPassword;

    private transient List<User> users;

    public String create() {
        try {
            User created = userService.create(newUser, initialPassword);
            FacesSupport.infoAfterRedirect("User " + created.getUsername() + " created.");
            return "/admin/users?faces-redirect=true";
        } catch (DuplicateUserException e) {
            if (e.isUsernameTaken()) {
                FacesSupport.fieldError("userForm:username", "This username is already taken.");
            }
            if (e.isEmailTaken()) {
                FacesSupport.fieldError("userForm:email", "This email is already used by another user.");
            }
            return null;
        }
    }

    public Role[] getRoles() {
        return Role.values();
    }

    public User getNewUser() { return newUser; }

    public String getInitialPassword() { return initialPassword; }
    public void setInitialPassword(String initialPassword) { this.initialPassword = initialPassword; }

    public List<User> getUsers() {
        if (users == null) {
            users = userService.allUsers();
        }
        return users;
    }
}
