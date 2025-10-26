package com.mimicry.Profile;

import com.mimicry.Friendship.FriendDTO;
import java.util.List;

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
