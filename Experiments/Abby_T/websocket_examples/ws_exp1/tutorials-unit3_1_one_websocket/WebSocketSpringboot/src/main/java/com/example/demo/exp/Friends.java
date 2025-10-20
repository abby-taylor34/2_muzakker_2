package com.example.demo.exp;

import jakarta.persistence.*;
import org.springframework.data.annotation.Id;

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
    @Column
    private String username;
    @Column
    private String friendUsername;
    //your two-way friends
    private List<Friends> friendList;
    //people you are trying to friend
    private List<Friends> pendingFriends;
    //people trying to friend you
    private List<Friends> pendingIncomingRequests;

    //the initial friends is just a username, an empty list for the friends contained, and if they are
    //currently friends with another user
    public Friends(String username, String friendUsername) {
        this.username = username;
        this.friendUsername = friendUsername;
        this.friendList = new ArrayList<>();
    }

    public Friends(String username){
        this.username = username;
        this.friendUsername = null;
        this.friendList = new ArrayList<>();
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

    public List<Friends> getFriendList() {
        return friendList;
    }

    public void setFriendList(List<Friends> friendList) {
        this.friendList = friendList;
    }

    public boolean havePendingRequest(Friends user, Friends friendToBe) {
        if(friendToBe.getPendingFriends().contains(user)) {
            return true;
        }
        return false;
    }
    public void addFriends(Friends user, Friends friends){
        if (havePendingRequest(user, friends)) {
            friendList.add(friends);
        }
        else{
            pendingFriends.add(friends);
        }
    }

    public void removeFriend(Friends friends){
        this.friendList.remove(friends);
    }

    public List<Friends> getPendingIncomingRequests() {
        return pendingIncomingRequests;
    }

    public void setPendingIncomingRequests(List<Friends> pendingIncomingRequests) {
        this.pendingIncomingRequests = pendingIncomingRequests;
    }

    public void addPendingFriends(Friends friends){
        this.pendingIncomingRequests.add(friends);
    }

    public void removePendingFriends(Friends friends){
        this.pendingIncomingRequests.remove(friends);
    }

    public List<Friends> getPendingFriends() {
        return pendingFriends;
    }

    public void setPendingFriends(List<Friends> pendingFriends) {
        this.pendingFriends = pendingFriends;
    }
}
