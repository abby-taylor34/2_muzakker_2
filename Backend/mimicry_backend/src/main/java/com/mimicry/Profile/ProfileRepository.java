package com.mimicry.Profile;

import com.mimicry.User.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ProfileRepository extends JpaRepository<Profile, Long> {
    Optional<Profile> findByPlayer(User player);

    Profile findByPlayer_Username(String toUsername);

    Profile findByPlayerId(Long id);
}
