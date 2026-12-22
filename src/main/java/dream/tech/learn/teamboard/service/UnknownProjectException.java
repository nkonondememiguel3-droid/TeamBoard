package dream.tech.learn.teamboard.service;

public class UnknownProjectException extends RuntimeException {

    public UnknownProjectException(String key) {
        super("No project with key " + key);
    }
}
