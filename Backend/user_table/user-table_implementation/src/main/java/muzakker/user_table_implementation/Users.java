package muzakker.user_table_implementation;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class Users {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long id;

    @Column(name = "username", nullable = false, unique = true) //makes sure that someone needs a user_id and that it cannot be the same as others
    private String username;

    @Column(name = "user_email", nullable = false, unique = true) //makes sure that everyone has one and it needs to be unique
    private String email;

    @Column(name = "user_password", nullable = false) //everyone must have a password
    private String user_password;

    //private String user_identifier; //two factor identification isn't necessary??

    /*
    private int user_highscore;
    later implementation for tracking the users highscore through the game
     */

    public Users(){}

    public Users(String user, String email, String password) {
        this.username = user;
        this.email = email;
        this.user_password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String user) {
        this.username = user;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUser_password() {
        return user_password;
    }

    public void setUser_password(String password) {
        this.user_password = password;
    }

    public Long getUser_id() {
        return id;
    }

    public void setUser_id(Long user_id) {
        this.id = user_id;
    }
}
