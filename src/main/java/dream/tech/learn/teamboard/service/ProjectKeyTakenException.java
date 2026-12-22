package dream.tech.learn.teamboard.service;

public class ProjectKeyTakenException extends RuntimeException {

    public ProjectKeyTakenException(String key) {
        super("A project with key " + key + " already exists");
    }
}
