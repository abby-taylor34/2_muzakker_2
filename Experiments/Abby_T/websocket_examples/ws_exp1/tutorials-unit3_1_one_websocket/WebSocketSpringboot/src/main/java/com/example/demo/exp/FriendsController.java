package com.example.demo.exp;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/friends")
public class FriendsController {
    @Autowired
    private FriendsService friendsService;

    public FriendsController(FriendsService friendsService) {
        this.friendsService = friendsService;
    }

    //return a list of accepted requests, so two-way friends for a user
    @GetMapping("{username}/friends")
    public List<Friends> findFriendsByUsername(@PathVariable String username){
        return friendsService.findByFriendUsernameAndAcceptedTrue(username);
    }

    //return a list of pending requests
    @GetMapping("{username}/pending")
    public List<Friends> findPendingFriendsByUsername(@PathVariable String username){
        return friendsService.findByFriendUsernameAndAcceptedFalse(username);
    }

    //accept request
    @PostMapping("{username}/accept")
    public String acceptFriends(@PathVariable String username, @RequestParam String requester){
        return friendsService.acceptFriendRequest(username, requester);
    }

    //add friend
    @PostMapping("{username}/add")
    public String addFriends(@PathVariable String username, @RequestParam String friendUser){
        return friendsService.sendFriendRequest(username, friendUser);
    }

    //remove friend
    @DeleteMapping("{username}/delete")
    public String deleteFriends(@PathVariable String username, @RequestParam String friendUser){
        return friendsService.removeFriend(username, friendUser);
    }
}
