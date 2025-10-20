package com.example.demo.exp;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController("{username}/friends")
public class FriendsController {

    @Autowired
    FriendsRepository friendRepository;

    //create dummy data
    @GetMapping("/create")
    public String createDummyFriends() {
        Friends f1 = new Friends("abby", "cole");
        Friends f2 = new Friends("cole", "abby");
        Friends f3 = new Friends("corbyn", "anna");
        Friends f4 = new Friends("anna", "corbyn");

        friendRepository.save(f1);
        friendRepository.save(f2);
        friendRepository.save(f3);
        friendRepository.save(f4);

        Friends df1 = new Friends("robert");
        Friends df2 = new Friends("muzakker");
        friendRepository.save(df1);
        friendRepository.save(df2);

        return "Data created successfully";
    }

    //add friend
    @PostMapping("{username}/add")
    public String addFriend(@PathVariable String username, @RequestParam String friendUser){
        Friends user = friendRepository.findByUsername(username).orElse(null);
        if(user == null) {
            return "User not found";
        }
        Friends friend = friendRepository.findByUsername(friendUser).orElse(null);
        if(friend == null) {
            return "Friend not found";
        }

        if (user.getUsername().equals(friend.getUsername())) {
            return "You are already friends!";
        }

        Friends success = new Friends(username, friendUser);
        user.addFriends(user, friend);
        friendRepository.save(success);
        return "Friend added successfully! Now they must add you back.";
    }

    //delete friend
    @DeleteMapping("{username}/remove")
    public String removeFriend(@PathVariable String username, @RequestParam String friendUser){
        Friends user = friendRepository.findByUsername(friendUser).orElse(null);
        if(user == null) {
            return "User not found";
        }
        Friends friendUsername = friendRepository.findByUsername(friendUser).orElse(null);
        if(friendUsername == null) {
            return "Friend not found";
        }

        if (user.getFriendList().contains(friendUsername)) {
            user.removeFriend(friendUsername);
            friendRepository.delete(friendUsername);
        }

        return "Friend removed successfully!";
    }

    //return a user's two-way friends
    @GetMapping("{username}/friends")
    public List<Friends> getFriends(@PathVariable String username){
        Friends user = friendRepository.findByUsername(username).orElse(null);
        if(user == null) {
            return null;
        }
        return user.getFriendList();
    }

    @GetMapping("{username}/pendingFriends")
    public List<Friends> getPendingFriends(@PathVariable String username){
        Friends user = friendRepository.findByUsername(username).orElse(null);
        if(user == null) {
            return null;
        }
        return user.getPendingFriends();
    }

    @GetMapping("{username}/pendingRequests")
    public List<Friends> getPendingRequests(@PathVariable String username){
        Friends user = friendRepository.findByUsername(username).orElse(null);
        if(user == null) {
            return null;
        }
        return user.getPendingIncomingRequests();
    }
}
