package onetoone.Items;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/*
@Author: Abby Taylor
@Date: 9/24/2025

This file serves as the connection between a JPA repo and the current Items repo for the mySQL connection and
communication between each.
 */
@Repository
public interface ItemRepository extends JpaRepository<Items, Integer> { }  // int matches item_id


