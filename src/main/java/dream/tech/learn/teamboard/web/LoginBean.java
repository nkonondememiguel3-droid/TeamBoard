package dream.tech.learn.teamboard.web;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.security.enterprise.AuthenticationStatus;
import jakarta.security.enterprise.SecurityContext;
import jakarta.security.enterprise.credential.Password;
import jakarta.security.enterprise.credential.UsernamePasswordCredential;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotBlank;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URISyntaxException;


import static jakarta.security.enterprise.authentication.mechanism.http.AuthenticationParameters.withParams;

/** AUTH-1 (sign in) and AUTH-2 (sign out). */
@Named
@RequestScoped
public class LoginBean {

    /** Same text whatever was wrong, so the page does not reveal which usernames exist. */
    static final String INVALID = "Invalid username or password";

    /** Open Liberty's cookie holding the originally requested URL; see originalRequestPath(). */
    private static final String ORIGINAL_URL_COOKIE = "WASReqURL";

    @Inject
    SecurityContext securityContext;

    @Inject
    FacesContext facesContext;

    @Inject
    ExternalContext externalContext;

    @NotBlank(message = "Enter your username")
    private String username;

    @NotBlank(message = "Enter your password")
    private String password;

    public String signIn() {
        AuthenticationStatus status = securityContext.authenticate(
                (HttpServletRequest) externalContext.getRequest(),
                (HttpServletResponse) externalContext.getResponse(),
                withParams()
                        .credential(new UsernamePasswordCredential(username.trim(), new Password(password)))
                        .newAuthentication(true));

        return switch (status) {
            // Signed in after being sent here from a protected page: Jakarta Security has already
            // redirected back to that page, so Faces must not write a response of its own.
            case SEND_CONTINUE -> {
                facesContext.responseComplete();
                yield null;
            }
            // Signed in. Go back to the page originally asked for, if there was one.
            case SUCCESS -> {
                String original = originalRequestPath();
                if (original == null) {
                    yield "/index?faces-redirect=true";
                }
                redirect(original);
                yield null;
            }
            case SEND_FAILURE, NOT_DONE -> {
                FacesSupport.error(INVALID);
                yield null;
            }
        };
    }

    /**
     * The page a signed-out visitor asked for before being sent to the login page (AUTH-1).
     *
     * The Jakarta Security spec lets an implementation redirect there itself (SEND_CONTINUE).
     * Open Liberty instead keeps the address in its WASReqURL cookie and returns SUCCESS, so we
     * read it here. Only a path inside this application is accepted, so a forged cookie cannot
     * send the user to another site (an "open redirect").
     */
    private String originalRequestPath() {
        Object cookie = externalContext.getRequestCookieMap().get(ORIGINAL_URL_COOKIE);
        if (!(cookie instanceof Cookie c) || c.getValue() == null) {
            return null;
        }
        try {
            URI uri = new URI(c.getValue());
            String path = uri.getRawPath();
            String context = externalContext.getRequestContextPath();
            if (path == null || !path.startsWith(context + "/") || path.startsWith("//")
                    || path.startsWith(context + "/login.xhtml")) {
                return null;
            }
            return uri.getRawQuery() == null ? path : path + "?" + uri.getRawQuery();
        } catch (URISyntaxException e) {
            return null;
        }
    }

    private void redirect(String path) {
        try {
            externalContext.redirect(path);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        facesContext.responseComplete();
    }

    public String signOut() {
        try {
            ((HttpServletRequest) externalContext.getRequest()).logout();
        } catch (ServletException e) {
            throw new IllegalStateException(e);
        }
        externalContext.invalidateSession();
        return "/login?faces-redirect=true";
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
