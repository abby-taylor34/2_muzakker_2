package com.mimicry.Friendship;

import com.mimicry.User.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FriendshipRepository extends JpaRepository<Friendship, Long> {

    // Find a friendship in one direction only
    Optional<Friendship> findByRequesterAndReceiver(User requester, User receiver);

    // Find a friendship between two users with a specific status (either direction)
    @Query("""
        SELECT f FROM Friendship f
        WHERE ((f.requester = :a AND f.receiver = :b) 
        OR (f.requester = :b AND f.receiver = :a))
        AND f.status = :status
    """)
    List<Friendship> findByUsersAndStatus(
            @Param("a") User a,
            @Param("b") User b,
            @Param("status") FriendshipStatus status
    );

    // Convenience methods for pending/accepted statuses
    default List<Friendship> findPendingBetween(User a, User b) {
        return findByUsersAndStatus(a, b, FriendshipStatus.PENDING);
    }

    default List<Friendship> findAcceptedBetween(User a, User b) {
        return findByUsersAndStatus(a, b, FriendshipStatus.ACCEPTED);
    }

    // Get all accepted friendships for a given user (either direction)
    @Query("""
        SELECT f FROM Friendship f
        WHERE (f.requester = :user OR f.receiver = :user)
        AND f.status = :status
    """)
    List<Friendship> findAllByUserAndStatus(
            @Param("user") User user,
            @Param("status") FriendshipStatus status
    );

    // Convenience method for all accepted friends
    default List<Friendship> findAllAcceptedFor(User user) {
        return findAllByUserAndStatus(user, FriendshipStatus.ACCEPTED);
    }

    /**
     * Finds all friendships where the user is either the requester or receiver.
     * Used for cleanup when deleting a user.
     */
    @Query("SELECT f FROM Friendship f WHERE f.requester.id = :userId OR f.receiver.id = :userId")
    List<Friendship> findByUserId(@Param("userId") Long userId);
}
