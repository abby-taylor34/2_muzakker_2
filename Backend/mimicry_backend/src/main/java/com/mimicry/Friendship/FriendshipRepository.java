package com.mimicry.Friendship;

import com.mimicry.User.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface FriendshipRepository extends JpaRepository<Friendship, Long> {

    Optional<Friendship> findByRequesterAndReceiver(User requester, User receiver);

    // For accepted friendships — we must check both directions
    @Query("""
        SELECT f FROM Friendship f
        WHERE ((f.requester = :a AND f.receiver = :b) 
        OR (f.requester = :b AND f.receiver = :a))
        AND f.status = com.mimicry.friendship.FriendshipStatus.ACCEPTED
    """)
    List<Friendship> findAcceptedBetween(User a, User b);

    // For pending requests — both directions
    @Query("""
        SELECT f FROM Friendship f
        WHERE ((f.requester = :a AND f.receiver = :b) 
        OR (f.requester = :b AND f.receiver = :a))
        AND f.status = com.mimicry.friendship.FriendshipStatus.PENDING
    """)
    List<Friendship> findPendingBetween(User a, User b);

    // All accepted friends for given user (either direction)
    @Query("""
        SELECT f FROM Friendship f
        WHERE (f.requester = :user OR f.receiver = :user)
        AND f.status = com.mimicry.friendship.FriendshipStatus.ACCEPTED
    """)
    List<Friendship> findAllAcceptedFor(User user);
}
