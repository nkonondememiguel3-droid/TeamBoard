package dream.tech.learn.jakarta.hello.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import java.util.UUID;

@Entity
public class User {
    @Id
    private UUID id;
    @Column(name = "user-name", nullable = false)
    private String userName;

    // constructor
    public User() { }

    public User(UUID id, String userName) {
        this.id = id;
        this.userName = userName;
    }

    // getters
    public UUID getId() { return id; }
    public String getUserName() { return userName; }

    // setters
    public void setId(UUID id) { this.id = id; }
    public void setUserName(String userName) { this.userName = userName; }
}
