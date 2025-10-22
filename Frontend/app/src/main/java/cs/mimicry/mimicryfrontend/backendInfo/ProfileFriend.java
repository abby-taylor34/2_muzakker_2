package cs.mimicry.mimicryfrontend.backendInfo;

/**
 * @author Corbyn Huynh
 * This class is used for the friends list in ProfileActivity. Creates a friend entry for the friends list
 * for user display.
 */
public class ProfileFriend {
    private String username; // user's friend username
    private String id; // user's friend player ID
    private String pfpURL; // user's friend profile picture URL (?) I'm not sure how we will be doing the images yet.

    // getters and setters for {username}, {id}, and {pfpURL}
    public void setUsername(String username) {this.username = username;}
    public String getUsername() {return username;}

    public void setId(String id) {this.id = id;}
    public String getId() {return id;}

    public void setPfpURL(String pfpURL) {this.pfpURL = pfpURL;}
    public String getPfpURL() {return pfpURL;}
}
