package cs.mimicry.mimicryfrontend.userInterface.UserProfile.Profile;

/**
 * @author Corbyn Huynh
 * This class is used for the friends list in ProfileActivity. Creates a friend entry for the friends list
 * for user display.
 */
public class ProfileFriendModel {
    private String username; // user's friend username
    private int friendId; // user's friend player ID
    private String pfpURL; // user's friend profile picture URL (?) I'm not sure how we will be doing the images yet.

    public ProfileFriendModel(String username, int id, String pfpURL) {
        this.username = username;
        this.friendId = id;
        this.pfpURL = pfpURL;
    }

    // getters and setters for {username}, {id}, and {pfpURL}
    public void setUsername(String username) {this.username = username;}
    public String getUsername() {return username;}

    public void setFriendId(int id) {this.friendId = id;}
    public int getFriendId() {return friendId;}

    public void setPfpURL(String pfpURL) {this.pfpURL = pfpURL;}
    public String getPfpURL() {return pfpURL;}
}
