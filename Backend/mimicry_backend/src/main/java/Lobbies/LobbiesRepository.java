package Lobbies;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LobbiesRepository extends JpaRepository<Lobbies, Long> {

}
