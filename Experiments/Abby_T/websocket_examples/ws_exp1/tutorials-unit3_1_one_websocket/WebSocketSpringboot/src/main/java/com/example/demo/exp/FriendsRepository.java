package com.example.demo.exp;

import org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;


@Repository
public interface FriendsRepository extends JpaRepository<Friends, String> {
    //returns confirmed friends
    List<Friends> findByUsernameAndAcceptedTrue(String username);
    //returns pending friends
    List<Friends> findByFriendUsernameAndAcceptedFalse(String username);
    //used to check is a pending request exists
    Optional<Friends> findByUsernameAndFriendUsername(String username, String friendUsername);
}
