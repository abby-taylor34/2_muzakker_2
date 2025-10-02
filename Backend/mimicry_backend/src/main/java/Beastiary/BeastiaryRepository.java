package Beastiary;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import User.User;
import Monster.Monster;
import Beastiary.Beastiary;
import java.util.List;
import java.util.Optional;

public interface BeastiaryRepository extends JpaRepository<Beastiary, Long> {
    // Find all entries for a given player
    List<Beastiary> findByPlayer(User player);

    // Find a specific monster for a player
    Optional<Beastiary> findByPlayerAndMonster(User player, Monster monster);

    // Check if player already discovered this monster
    boolean existsByPlayerAndMonster(User player, Monster monster);
}