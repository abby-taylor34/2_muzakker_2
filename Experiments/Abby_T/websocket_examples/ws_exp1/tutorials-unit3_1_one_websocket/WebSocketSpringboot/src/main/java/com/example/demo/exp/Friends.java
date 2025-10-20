package com.example.demo.exp;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Friends")
public class Friends {
    //this class would be used to create a Friends object that will connect Users and
    //bring forth infrastructure to make sure notifications and friends can be made possible
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String username;
    @Column(nullable = false)
    private String friendUsername;
    @Column(nullable = false)
    //true for yes, false for pending
    private boolean accepted;

    public Friends(String username, String friendUsername) {
        this.username = username;
        this.friendUsername = friendUsername;
        this.accepted = false;
    }

    public Friends(){}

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

    public String getFriendUsername() {
        return friendUsername;
    }

    public void setFriendUsername(String friendUsername) {
        this.friendUsername = friendUsername;
    }

    public boolean isAccepted() {
        return accepted;
    }

    public void setAccepted(boolean accepted) {
        this.accepted = accepted;
    }
}
