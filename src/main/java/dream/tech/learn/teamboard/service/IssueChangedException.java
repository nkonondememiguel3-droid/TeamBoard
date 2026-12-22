package dream.tech.learn.teamboard.service;

/** Thrown when an issue was saved by someone else after it was loaded (optimistic locking). */
public class IssueChangedException extends RuntimeException {

    public IssueChangedException(String key, Throwable cause) {
        super("Issue " + key + " was changed by someone else", cause);
    }
}
