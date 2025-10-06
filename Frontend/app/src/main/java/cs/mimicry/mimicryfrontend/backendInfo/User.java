package cs.mimicry.mimicryfrontend.backendInfo;

import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

public class User extends AppCompatActivity {

    private String username;
    private String password;

    private String email;
    private int id;
    private int times_user_changed;
    private boolean is_admin;
    public User(int id, String username, String email, String password, int times_user_changed, boolean is_admin){
        username = this.username;
        password = this.password;
        email = this.email;
        id = this.id;
        times_user_changed = this.times_user_changed;
        is_admin = this.is_admin;


    }
    public String getUsername(){
        return username;
    }

    public String getPassword(){
        return password;
    }

    public String getEmail(){
        return email;
    }

    public int getId(){
        return id;
    }
    public int getTimes_user_changed(){
        return times_user_changed;
    }

    public boolean getIs_Admin(){
        return is_admin;
    }
}

