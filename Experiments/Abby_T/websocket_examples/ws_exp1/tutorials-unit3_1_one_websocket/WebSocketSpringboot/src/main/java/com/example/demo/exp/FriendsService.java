package com.example.demo.exp;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FriendsService {
    @Autowired
    private FriendsRepository friendsRepository;

    public FriendsService(FriendsRepository friendsRepository) {
        this.friendsRepository = friendsRepository;
    }

    //return a list of accepted requests, so two-way friends for a user
    public List<Friends> findByFriendUsernameAndAcceptedTrue(String username) {
        return friendsRepository.findByUsernameAndAcceptedTrue(username);
    }

    //return the list of pending requests for a user
    public List<Friends> findByFriendUsernameAndAcceptedFalse(String username) {
        return friendsRepository.findByFriendUsernameAndAcceptedFalse(username);
    }

    //send a friend request
    @Transactional
    public String sendFriendRequest(String username, String friendUsername) {
        if (friendsRepository.findByUsernameAndFriendUsername(username, friendUsername).isPresent()) {
            return "Friend request already exists!";
        }

        Friends request = new Friends(username, friendUsername);
        friendsRepository.save(request);
        return "Friend request sent successfully!";
    }

    //accept a friend request
    @Transactional
    public String acceptFriendRequest(String username, String requester) {
        var optionalRequest = friendsRepository.findByUsernameAndFriendUsername(requester, username);
        if (optionalRequest.isPresent() && !optionalRequest.get().isAccepted()) {
            Friends request = optionalRequest.get();
            request.setAccepted(true);
            friendsRepository.save(request);

            // Also create the reverse direction for mutual friendship
            Friends reverse = new Friends(username, requester);
            reverse.setAccepted(true);
            friendsRepository.save(reverse);

            return "Friend request accepted";
        }
        return "No pending request found";
    }

    //remove a friend
    @Transactional
    public String removeFriend(String username, String friendUsername) {
        friendsRepository.findByUsernameAndFriendUsername(username, friendUsername)
                .ifPresent(friendsRepository::delete);

        friendsRepository.findByUsernameAndFriendUsername(friendUsername, username)
                .ifPresent(friendsRepository::delete);

        return "Friend removed";
    }
}
