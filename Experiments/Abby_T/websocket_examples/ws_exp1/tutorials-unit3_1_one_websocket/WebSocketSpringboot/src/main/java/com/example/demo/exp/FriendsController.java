package com.example.demo.exp;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController("/friends")
public class FriendsController {
    //add friend function
    //remove friend
    //see friends
    //search for person to friend
    //create dummy data
    @Autowired
    FriendsRepository friendRepository;

    //create dummy data
    @GetMapping("/create")
    public String createDummyFriends() {
        Friends f1 = new Friends("abby");
        Friends f2 = new Friends("cole");
        Friends f3 = new Friends("corbyn");
        Friends f4 = new Friends("anna");

        friendRepository.save(f1);
        friendRepository.save(f2);
        friendRepository.save(f3);
        friendRepository.save(f4);

        return "Data created successfully";
    }

    @PostMapping("/add/{username}")
    public String addFriend(@PathVariable String username){

    }
}
