package com.example.demo.exp;

import com.example.demo.websocket.FriendsWebsocket;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FriendsService {

    private static final Logger logger = LoggerFactory.getLogger(FriendsService.class);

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

        FriendsWebsocket.sendNotification(new FriendsNotification(username, friendUsername, "Friend request recieved."));
        logger.info("Friend request sent from {} to {}.", username, friendUsername);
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

            FriendsNotification f1 = new FriendsNotification(username, requester, "Your friend request to " + requester + " was accepted.");
            FriendsNotification f2 = new FriendsNotification(requester, username, "Friend request to " + username + " was accepted.");
            FriendsWebsocket.sendNotification(f1);
            FriendsWebsocket.sendNotification(f2);
            logger.info("Friend request accepted from {} to {}.", username, requester);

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

        FriendsWebsocket.sendNotification(new FriendsNotification(username, friendUsername, "Friend removed."));
        FriendsWebsocket.sendNotification(new FriendsNotification(friendUsername, username, "Friend removed."));
        logger.info("{}} removed {}.", username, friendUsername);
        return "Friend removed";
    }

    //get the users friends list
    @Transactional
    public List<Friends> viewFriends(String username) {
        return findByFriendUsernameAndAcceptedTrue(username);
    }

    //get the users requests list
    @Transactional
    public List<Friends> viewRequests(String username){
        return findByFriendUsernameAndAcceptedFalse(username);
    }

    @Transactional
    public String sendBroadcast(String message) {
        return FriendsWebsocket.sendBroadcast(message);
    }
}
