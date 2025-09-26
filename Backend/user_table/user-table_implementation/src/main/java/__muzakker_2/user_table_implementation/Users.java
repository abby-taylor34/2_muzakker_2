package __muzakker_2.user_table_implementation;

import jakarta.persistence.*;

@Entity
@Table(name = "Users", uniqueConstraints = {@UniqueConstraint(columnNames = {"user_id"})})
public class Users {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)  // Auto-increment PK
    private Long id;

    @Column(nullable = false, unique = true)
    private String user_id;

    private String user_email;
    private String user_password;
    private String user_identifier;
    private int user_highscore;

    public Users(){}

    public Users(String id, String email, String password, String identifier) {
        this.user_id = id;
        this.user_email = email;
        this.user_password = password;
        this.user_identifier = identifier;
    }

    public String getUser_id() {
        return user_id;
    }

    public void setUser_id(String id) {
        this.user_id = id;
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

    public int getUser_highscore() {
        return user_highscore;
    }

    public void setUser_highscore(int highscore) {
        this.user_highscore = highscore;
    }
}
