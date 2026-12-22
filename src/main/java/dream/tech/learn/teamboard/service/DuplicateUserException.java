package dream.tech.learn.teamboard.service;

/** A new user's username and/or email is already used by another user. */
public class DuplicateUserException extends RuntimeException {

    private final boolean usernameTaken;
    private final boolean emailTaken;

    public DuplicateUserException(boolean usernameTaken, boolean emailTaken) {
        super("Username or email already in use");
        this.usernameTaken = usernameTaken;
        this.emailTaken = emailTaken;
    }

    public boolean isUsernameTaken() {
        return usernameTaken;
    }

    public boolean isEmailTaken() {
        return emailTaken;
    }
}
