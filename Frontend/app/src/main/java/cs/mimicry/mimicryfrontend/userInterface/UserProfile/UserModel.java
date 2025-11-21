package cs.mimicry.mimicryfrontend.userInterface.UserProfile;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

public class UserModel extends AppCompatActivity implements Parcelable {

    private String username;
    private String password;
    private String email;
    private int id;
    private int times_user_changed;
    private boolean is_admin;
    private String webSocketURL;

    public UserModel(int id, String username, String email, String password, int times_user_changed, boolean is_admin, String webSocketURL){
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = email;
        this.times_user_changed = times_user_changed;
        this.is_admin = is_admin;
        this.webSocketURL = webSocketURL;
    }

    protected UserModel(Parcel in) {
        username = in.readString();
        password = in.readString();
        email = in.readString();
        id = in.readInt();
        times_user_changed = in.readInt();
        is_admin = in.readByte() != 0;
        webSocketURL = in.readString();
    }

    public static final Creator<UserModel> CREATOR = new Creator<UserModel>() {
        @Override
        public UserModel createFromParcel(Parcel in) {
            return new UserModel(in);
        }

        @Override
        public UserModel[] newArray(int size) {
            return new UserModel[size];
        }
    };

    //SET AND GET USERNAME
    public String getUsername(){
        return username;
    }
    public void setUsername(String newUsername){ this.username = newUsername;}

    //SET AND GET PASSWORD
    public String getPassword(){
        return password;
    }
    public void setPassword(String newPassword){ this.password = newPassword;}

    //SET AND GET EMAIL
    public String getEmail(){
        return email;
    }
    public void setEmail(String newEmail){ this.email = newEmail; }

    //SET AND GET ID
    public int getId(){ return id;}
    public void setId(int newId){ this.id = newId;}

    //SET AND GET TIMES USER CHANGED USERNAME
    public int getTimes_user_changed(){
        return times_user_changed;
    }
    public void setTimes_user_changed(int newSetTimes_user_changes){this.times_user_changed = newSetTimes_user_changes;}

    //SET AND GET IS USER AN ADMIN
    public boolean getIs_Admin(){
        return is_admin;
    }
    public void setIs_Admin(boolean newIs_admin){this.is_admin = newIs_admin;}

    public String getWebSocketURL(){return webSocketURL;}
    public void setWebSocketURL(String webSocketURL){
        this.webSocketURL = webSocketURL;
    }

    //PARCELABLE STUFF
    @Override
    public int describeContents() {
            return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(username);
        dest.writeString(password);
        dest.writeString(email);
        dest.writeInt(id);
        dest.writeInt(times_user_changed);
        dest.writeByte((byte) (is_admin ? 1 : 0));
        dest.writeString(webSocketURL);
    }
}

