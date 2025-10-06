package com.mimicry.Monster;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MonsterRepository extends JpaRepository<Monster, Long> {

    // Optional: find a monster by its name
    Optional<Monster> findByName(String name);

    // Optional: check if a monster exists by name
    boolean existsByName(String name);
}
