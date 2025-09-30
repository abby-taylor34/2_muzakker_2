package __muzakker_2.user_table_implementation;

import jakarta.persistence.*;

@Entity
@Table(name = "users", uniqueConstraints = {@UniqueConstraint(columnNames = {"user_id"})})
public class Users {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)  // Auto-increment PK
    private Long user_id;

    @Column(nullable = false, unique = true) //makes sure that someone needs a user_id and that it cannot be the same as others
    private String username;

    @Column(nullable = false, unique = true) //makes sure that everyone has one and it needs to be unique
    private String user_email;

    @Column(nullable = false) //everyone must have a password
    private String user_password;

    private String user_identifier; //two factor identification isn't necessary??

    /*
    private int user_highscore;
    later implementation for tracking the users highscore through the game
     */

    public Users(){}

    public Users(String user, String email, String password, String identifier) {
        this.username = user;
        this.user_email = email;
        this.user_password = password;
        this.user_identifier = identifier;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String user) {
        this.username = user;
    }

    public String getUser_email() {
        return user_email;
    }

    public void setUser_email(String email) {
        this.user_email = email;
    }

    public String getUser_password() {
        return user_password;
    }

    public void setUser_password(String password) {
        this.user_password = password;
    }

    public String getUser_identifier() {
        return user_identifier;
    }

    public void setUser_identifier(String identifier) {
        this.user_identifier = identifier;
    }
}
