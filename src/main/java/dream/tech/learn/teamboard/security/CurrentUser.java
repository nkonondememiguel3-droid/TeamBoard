package dream.tech.learn.teamboard.security;

import dream.tech.learn.teamboard.domain.User;
import dream.tech.learn.teamboard.service.UserService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.security.enterprise.SecurityContext;

import java.security.Principal;

/**
 * The signed-in user for the current request, e.g. #{currentUser.displayName} or
 * #{currentUser.admin} in pages. The name comes from Jakarta Security's SecurityContext; the
 * User entity is loaded once per request.
 */
@Named
@RequestScoped
public class CurrentUser {

    @Inject
    SecurityContext securityContext;

    @Inject
    UserService users;

    private User user;
    private boolean loaded;

    /** The signed-in user, or null for a visitor who is not signed in. */
    public User getUser() {
        if (!loaded) {
            Principal principal = securityContext.getCallerPrincipal();
            user = principal == null ? null : users.findByUsername(principal.getName()).orElse(null);
            loaded = true;
        }
        return user;
    }

    public boolean isSignedIn() {
        return getUser() != null;
    }

    public boolean isAdmin() {
        return securityContext.isCallerInRole(Roles.ADMIN);
    }

    public String getDisplayName() {
        return isSignedIn() ? user.getDisplayName() : "";
    }
}
