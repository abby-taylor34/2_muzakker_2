package User;

import jakarta.persistence.*;

@Entity
@Table (name = "user")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long id;

    @Column(name = "username", nullable = false, unique = true)
    private String username;

    @Column(name = "user_email", nullable = false, unique = true)
    private String email;

    @Column(name = "user_password",  nullable = false)
    private String password;

    @Column(name = "times_user_changed")
    private int times_user_changes;

    @Column(name = "is_admin")
    private boolean is_admin;

    public User(String username, String email, String password) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.times_user_changes = 0;
        this.is_admin = false;
    }

    public User() {
    }
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public int getTimes_user_changes() {
        return times_user_changes;
    }

    public void setTimes_user_changes(int times_user_changes) {
        this.times_user_changes = times_user_changes;
    }

    public boolean isIs_admin() {
        return is_admin;
    }

    public void setIs_admin(boolean is_admin) {
        this.is_admin = is_admin;
    }
}
