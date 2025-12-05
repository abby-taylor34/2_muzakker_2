package com.mimicry.Friendship;

import com.mimicry.User.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Represents a friendship relationship between two users.
 *
 * This entity stores both the requester and receiver of a friendship request,
 * the current status of the friendship, and timestamps indicating when the
 * relationship was created or last updated.
 *
 * The combination of requester and receiver is enforced as unique to ensure
 * that duplicate friendship records cannot be created.
 *
 * AUTHOR: ANNA HLUSAK
 */
@Entity
@Table(name = "friendships",
        uniqueConstraints = @UniqueConstraint(columnNames = {"requester_id", "receiver_id"}))
public class Friendship {

    /**
     * Primary key for the friendship entry.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * User who sent the friendship request.
     * Loaded lazily for performance.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requester_id", nullable = false)
    private User requester;

    /**
     * User who received the friendship request.
     * Loaded lazily for performance.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receiver_id", nullable = false)
    private User receiver;

    /**
     * Current status of the friendship such as pending, accepted, or declined.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FriendshipStatus status;

    /**
     * Date and time when the friendship record was created.
     */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    /**
     * Date and time when the friendship record was last updated.
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Default constructor required by JPA.
     */
    public Friendship() {}

    /**
     * Constructs a new friendship record with the given requester,
     * receiver, and initial status.
     *
     * @param requester the user sending the request
     * @param receiver the user receiving the request
     * @param status the initial friendship status
     */
    public Friendship(User requester, User receiver, FriendshipStatus status) {
        this.requester = requester;
        this.receiver = receiver;
        this.status = status;
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Updates the timestamp before the entity is modified in the database.
     */
    @PreUpdate
    public void updateTimestamp() {
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Getters and Setters for all fields.
     * Used by JPA and frameworks like Spring Boot for data binding.
     */
    public Long getId() { return id; }

    public User getRequester() { return requester; }
    public void setRequester(User requester) { this.requester = requester; }

    public User getReceiver() { return receiver; }
    public void setReceiver(User receiver) { this.receiver = receiver; }

    public FriendshipStatus getStatus() { return status; }
    public void setStatus(FriendshipStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
