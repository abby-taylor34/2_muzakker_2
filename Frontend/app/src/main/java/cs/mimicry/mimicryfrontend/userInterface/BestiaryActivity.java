package cs.mimicry.mimicryfrontend.userInterface;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

import cs.mimicry.mimicryfrontend.R;
import cs.mimicry.mimicryfrontend.backendInfo.BestiaryMonsterEntry;
import cs.mimicry.mimicryfrontend.backendInfo.User;

public class BestiaryActivity extends AppCompatActivity {

    private User user;
    private List<BestiaryMonsterEntry> userBestiary;
    private int index;

    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bestiary);

    }

    private List<BestiaryMonsterEntry> getBestiaryInfo() {
        return null;
    }

}
