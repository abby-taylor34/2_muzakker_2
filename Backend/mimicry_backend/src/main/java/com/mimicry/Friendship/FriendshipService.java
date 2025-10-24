package com.mimicry.Friendship;

import com.mimicry.User.User;
import com.mimicry.User.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class FriendshipService {

    private final FriendshipRepository friendshipRepository;
    private final UserRepository userRepository;

    public FriendshipService(FriendshipRepository friendshipRepository, UserRepository userRepository) {
        this.friendshipRepository = friendshipRepository;
        this.userRepository = userRepository;
    }

    // SEND REQUEST
    @Transactional
    public Friendship sendRequest(Long requesterId, Long receiverId) {
        if (requesterId.equals(receiverId)) {
            throw new IllegalArgumentException("You cannot friend yourself.");
        }

        User requester = userRepository.findById(requesterId)
                .orElseThrow(() -> new IllegalArgumentException("Requester not found"));
        User receiver = userRepository.findById(receiverId)
                .orElseThrow(() -> new IllegalArgumentException("Receiver not found"));

        // Check if accepted or pending already exists in either direction
        List<Friendship> existingAccepted = friendshipRepository.findAcceptedBetween(requester, receiver);
        if (!existingAccepted.isEmpty()) {
            throw new IllegalStateException("You are already friends.");
        }

        List<Friendship> existingPending = friendshipRepository.findPendingBetween(requester, receiver);
        if (!existingPending.isEmpty()) {
            throw new IllegalStateException("A pending request already exists.");
        }

        Friendship f = new Friendship(requester, receiver, FriendshipStatus.PENDING);
        return friendshipRepository.save(f);
    }

    // ACCEPT REQUEST
    @Transactional
    public Friendship acceptRequest(Long friendshipId, Long receiverId) {
        Friendship f = friendshipRepository.findById(friendshipId)
                .orElseThrow(() -> new IllegalArgumentException("Friendship not found"));

        // ensure the receiverId matches the receiver
        if (!f.getReceiver().getId().equals(receiverId)) {
            throw new IllegalStateException("Only the receiver can accept the request");
        }

        f.setStatus(FriendshipStatus.ACCEPTED);
        f.setUpdatedAt(LocalDateTime.now());
        return friendshipRepository.save(f);
    }

    // REJECT REQUEST (DELETE)
    @Transactional
    public void rejectRequest(Long friendshipId, Long receiverId) {
        Friendship f = friendshipRepository.findById(friendshipId)
                .orElseThrow(() -> new IllegalArgumentException("Friendship not found"));

        if (!f.getReceiver().getId().equals(receiverId)) {
            throw new IllegalArgumentException("You are not allowed to reject this request.");
        }

        friendshipRepository.delete(f);
    }

    // UNFRIEND
    @Transactional
    public void deleteFriendship(Long friendshipId) {
        friendshipRepository.deleteById(friendshipId);
    }

    // VIEW HELPERS
    public Optional<Friendship> findByRequesterAndReceiver(Long requesterId, Long receiverId) {
        User requester = userRepository.findById(requesterId).orElse(null);
        User receiver = userRepository.findById(receiverId).orElse(null);
        if (requester == null || receiver == null) return Optional.empty();
        return friendshipRepository.findByRequesterAndReceiver(requester, receiver);
    }

    public Optional<Friendship> findAcceptedBetween(Long aId, Long bId) {
        User a = userRepository.findById(aId).orElse(null);
        User b = userRepository.findById(bId).orElse(null);
        if (a == null || b == null) return Optional.empty();
        List<Friendship> list = friendshipRepository.findAcceptedBetween(a, b);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public Optional<Friendship> findPendingBetween(Long aId, Long bId) {
        User a = userRepository.findById(aId).orElse(null);
        User b = userRepository.findById(bId).orElse(null);
        if (a == null || b == null) return Optional.empty();
        List<Friendship> list = friendshipRepository.findPendingBetween(a, b);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    // FOR FRIEND LIST DISPLAY
    public List<FriendDTO> getAcceptedFriends(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        List<Friendship> rows = friendshipRepository.findAllAcceptedFor(user);

        return rows.stream().map(f -> {
            User other = f.getRequester().getId().equals(userId)
                    ? f.getReceiver()
                    : f.getRequester();

            return new FriendDTO(f.getId(), other.getId(), other.getUsername());
        }).collect(Collectors.toList());
    }
}
