package com.mimicry.User;

import com.mimicry.Profile.Profile;
import jakarta.persistence.*;

/**
 * Author: Abby Taylor
 * Date: 10/01/2025
 *
 * The com.mimicry.com.mimicry.Lobbies.Lobbies.User class provides the basic construction for the com.mimicry.com.mimicry.Lobbies.Lobbies.User object. Each com.mimicry.com.mimicry.Lobbies.Lobbies.User has a id, username, email, password,
 * times they changed their username, and a admin parameter. com.mimicry.com.mimicry.Lobbies.Lobbies.User username and email cannot be empty and must be unique
 * (one per com.mimicry.com.mimicry.Lobbies.Lobbies.User, no two accounts can match), as well as password also must exist. The times a user changes their username
 * is kept track of and is available for frontend development per their request. The admin boolean is to differentiate the account
 * types available via the project specifications.
 */
@Entity
//take will show as "user" in mySQL
@Table (name = "user")
public class User {
    /**
    The id serves the purpose of being a unique identifier for each com.mimicry.com.mimicry.Lobbies.Lobbies.User entered into the database.
    This id is used for getting, updating, and deleting certain com.mimicry.com.mimicry.Lobbies.Lobbies.User profiles via their id.
    This parameter also automatically increases by one and is assigned to each com.mimicry.com.mimicry.Lobbies.Lobbies.User object
    when the com.mimicry.com.mimicry.Lobbies.Lobbies.User is put into the database.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long id;

    /**
    The com.mimicry.com.mimicry.Lobbies.Lobbies.User username is another form of a unique identifier for a com.mimicry.com.mimicry.Lobbies.Lobbies.User. Many of the functions of their username
    will be used in terms of identifying owners of com.mimicry.com.mimicry.Lobbies.Lobbies and for things such as inviting people to com.mimicry.com.mimicry.Lobbies.Lobbies
    in future implementations.

    Only one com.mimicry.com.mimicry.Lobbies.Lobbies.User object can have their unique username.
     */
    @Column(name = "username", nullable = false, unique = true)
    private String username;

    /**
    The com.mimicry.com.mimicry.Lobbies.Lobbies.User's email is also another form of a unique identifier for a com.mimicry.com.mimicry.Lobbies.Lobbies.User. The email will function as a hub for
    developer communication with further implementation and can be used as a recovery address for things such as
    lost passwords or usernames.

    Only one com.mimicry.com.mimicry.Lobbies.Lobbies.User object can have their unique email.
     */
    @Column(name = "user_email", nullable = false, unique = true)
    private String email;

    /**
    The com.mimicry.com.mimicry.Lobbies.Lobbies.User's password must exist for their profile to be acceptable. At this current moment (10/1), implementation
    for encryption has not been achieved nor has any type of specifications for passwords such as one capital letter and/or
    a special character.
     */
    @Column(name = "user_password",  nullable = false)
    private String password;

    /**
    The com.mimicry.com.mimicry.Lobbies.Lobbies.User's times they have changed their username was a suggestion via Frontend developer Cole Flickinger.
    With this implementation, it will allow Frontend to track how many times they have changed their username
    and perhaps invoke a limit if being abused.
     */
    @Column(name = "times_user_changed")
    private int times_user_changes;

    /**
    The com.mimicry.com.mimicry.Lobbies.Lobbies.User's admin status was another suggestion via Front developer Cole Flickinger.
    With this feature, it will allow the Mimicry team and other collaborators to have specific access to rooms and
    features within the system when logging in. The complete implementation has not been completely done, so more
    to come.
     */
    @Column(name = "is_admin")
    private boolean is_admin;

    /**
     * This is the public constructor for taking in objects used in JSON body format to assign to a new com.mimicry.com.mimicry.Lobbies.Lobbies.User.
     *
     * @param username
     * @param email
     * @param password
     */
    public User(String username, String email, String password) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.times_user_changes = 0;
        this.is_admin = false;
    }

    /**
     * Another empty contructor for project flow.
     */
    public User() {
    }

    /**
     * This function gets the current com.mimicry.com.mimicry.Lobbies.Lobbies.User's id for which they are trying to fetch.
     *
     * Mainly used in the Controller for things like GET, PUT, DELETE
     * @return int id
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the com.mimicry.com.mimicry.Lobbies.Lobbies.User's id.
     *
     * @param id
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * This function gets the current com.mimicry.com.mimicry.Lobbies.Lobbies.User's username for which they are trying to fetch.
     *
     * @return String username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Sets the com.mimicry.com.mimicry.Lobbies.Lobbies.User's username.
     *
     * @param username
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * This function gets the current com.mimicry.com.mimicry.Lobbies.Lobbies.User's email for which they are trying to fetch.
     * @return String email
     */
    public String getEmail() {
        return email;
    }

    /**
     * Sets the com.mimicry.com.mimicry.Lobbies.Lobbies.User's email.
     *
     * @param email
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * This function gets the current com.mimicry.com.mimicry.Lobbies.Lobbies.User's password for which they are trying to fetch.
     *
     * @return String password
     */
    public String getPassword() {
        return password;
    }

    /**
     * Sets the com.mimicry.com.mimicry.Lobbies.Lobbies.User's password
     *
     * @param password
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * This function gets the current com.mimicry.com.mimicry.Lobbies.Lobbies.User's times they have tried to change their username for which
     * they are trying to fetch.
     *
     * @return int times_user_changed
     */
    public int getTimes_user_changes() {
        return times_user_changes;
    }

    /**
     * Sets the com.mimicry.com.mimicry.Lobbies.Lobbies.User's times_user_changes
     *
     * @param times_user_changes
     */
    public void setTimes_user_changes(int times_user_changes) {
        this.times_user_changes = times_user_changes;
    }

    /**
     * This function gets the current com.mimicry.com.mimicry.Lobbies.Lobbies.User's admin status for which they are trying to fetch.
     *
     * @return boolean is_admin
     */
    public boolean isIs_admin() {
        return is_admin;
    }

    /**
     * Sets the com.mimicry.com.mimicry.Lobbies.Lobbies.User's admin status.
     *
     * @param is_admin
     */
    public void setIs_admin(boolean is_admin) {
        this.is_admin = is_admin;
    }
}
