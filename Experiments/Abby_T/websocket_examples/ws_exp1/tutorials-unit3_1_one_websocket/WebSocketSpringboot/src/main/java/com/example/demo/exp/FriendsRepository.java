package com.example.demo.exp;

import org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;


@Repository
public interface FriendsRepository extends JpaRepository<Friends, String> {
    Optional<Friends> findByUsername(String username);
}
