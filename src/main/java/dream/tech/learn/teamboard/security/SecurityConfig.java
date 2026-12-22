package dream.tech.learn.teamboard.security;

import jakarta.annotation.security.DeclareRoles;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.security.enterprise.authentication.mechanism.http.CustomFormAuthenticationMechanismDefinition;
import jakarta.security.enterprise.authentication.mechanism.http.LoginToContinue;
import jakarta.security.enterprise.identitystore.DatabaseIdentityStoreDefinition;
import jakarta.security.enterprise.identitystore.Pbkdf2PasswordHash;

/**
 * How TeamBoard authenticates, declared with Jakarta Security annotations.
 *
 * Authentication mechanism (how credentials arrive): a custom form. The login page is an ordinary
 * Faces view whose bean calls SecurityContext.authenticate(). When a signed-out user asks for a
 * protected page, LoginToContinue redirects them to /login.xhtml and, after sign-in, back to the
 * page they asked for.
 *
 * Identity store (where credentials are checked): the app_user table, through the datasource in
 * server.xml. The caller query only finds active users, so deactivated users cannot sign in.
 * Passwords are compared with PBKDF2 hashes. The groups query returns the user's role, which
 * becomes their Jakarta EE role (ADMIN or MEMBER) for web.xml constraints and isCallerInRole().
 */
@CustomFormAuthenticationMechanismDefinition(
        loginToContinue = @LoginToContinue(
                loginPage = "/login.xhtml",
                useForwardToLogin = false,
                errorPage = ""))
@DatabaseIdentityStoreDefinition(
        dataSourceLookup = "jdbc/teamboard",
        callerQuery = "select password_hash from app_user where username = ? and active = true",
        groupsQuery = "select role from app_user where username = ?",
        hashAlgorithm = Pbkdf2PasswordHash.class)
@DeclareRoles({Roles.ADMIN, Roles.MEMBER})
@ApplicationScoped
public class SecurityConfig {
}
