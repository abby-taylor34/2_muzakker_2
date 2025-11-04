package com.mimicry.Profile;

import com.mimicry.User.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

/**
 * Author: Anna Hlusak
 *
 * Functions of the ProfileRepository belonging to the Profile table.
 */
public interface ProfileRepository extends JpaRepository<Profile, Long> {
    Optional<Profile> findByPlayer(User player);
    Optional<Profile> findByPlayer_Id(Long userId);
    boolean existsByPlayer_Id(Long userId);
}
