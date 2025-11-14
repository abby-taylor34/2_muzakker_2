package com.mimicry.Profile;

import com.mimicry.Friendship.FriendDTO;
import java.util.List;

/**
 * Author: Anna Hlusak
 *
 * Returns a DTO for frontend displaying the friends of a given user.
 **/
public class ProfileWithFriendsDTO {
    private ProfileViewResponseDTO profile;
    private List<FriendDTO> friends;

    public ProfileWithFriendsDTO(ProfileViewResponseDTO profile, List<FriendDTO> friends) {
        this.profile = profile;
        this.friends = friends;
    }

    public ProfileViewResponseDTO getProfile() { return profile; }
    public List<FriendDTO> getFriends() { return friends; }
}
