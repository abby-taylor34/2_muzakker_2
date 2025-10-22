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


    @PostMapping("/request")
    public String sendFriendRequest(@RequestParam String username, @RequestParam String friendUsername) {
        return friendsService.sendFriendRequest(username, friendUsername);
    }

    @PostMapping("/accept")
    public String acceptFriendRequest(@RequestParam String username, @RequestParam String requester) {
        return friendsService.acceptFriendRequest(username, requester);
    }

    @PostMapping("/remove")
    public String removeFriend(@RequestParam String username, @RequestParam String friendUsername) {
        return friendsService.removeFriend(username, friendUsername);
    }

    @PostMapping("/admin/broadcast")
    public String sendAdminBroadcast(@RequestParam String message) {
        return friendsService.sendBroadcast(message);
    }
}
