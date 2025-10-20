package com.example.demo.exp;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;


public class Friends {
    //this class would be used to create a Friends object that will connect Users and
    //bring forth infrastructure to make sure notifications and friends can be made possible
    private String username;
    private boolean areFriends;
    private List<String> friends;

    //the initial friends is just a username, an empty list for the friends contained, and if they are
    //currently friends with another user
    public Friends(String username) {
        this.username = username;
        this.areFriends = false;
        this.friends = new ArrayList<>();
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public boolean isAreFriends() {
        return areFriends;
    }

    public void setAreFriends(boolean areFriends) {
        this.areFriends = areFriends;
    }

    public List<String> getFriends() {
        return friends;
    }

    public void setFriends(List<String> friends) {
        this.friends = friends;
    }
}
