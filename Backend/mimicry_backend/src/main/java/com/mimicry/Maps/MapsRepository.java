package com.mimicry.Maps;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface MapsRepository extends JpaRepository<Maps, Long> {
    Optional<Maps> findByMapId(String mapId);
    List<Maps> findByActiveTrue();
}
