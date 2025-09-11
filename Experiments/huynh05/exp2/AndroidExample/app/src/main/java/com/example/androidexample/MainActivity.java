package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import org.w3c.dom.Text;

/*

1. To run this project, open the directory "Android Example", otherwise it may not recognize the file structure properly

2. Ensure you are using a compatible version of gradle, to do so you need to check 2 files.

    AndroidExample/Gradle Scripts/build.gradle
    Here, you will have this block of code. Ensure it is set to a compatible version,
    in this case 8.12.2 should be sufficient:
        plugins {
            id 'com.android.application' version '8.12.2' apply false
        }

    Gradle Scripts/gradle-wrapper.properties

3. This file is what actually determines the Gradle version used, 8.13 should be sufficient.
    "distributionUrl=https\://services.gradle.org/distributions/gradle-8.13-bin.zip" ---Edit the version if needed

4. You might be instructed by the plugin manager to upgrade plugins, accept it and you may execute the default selected options.

5. Press "Sync project with gradle files" located at the top right of Android Studio,
   once this is complete you will be able to run the app

   This version is compatible with both JDK 17 and 21. The Java version you want to use can be
   altered in Android Studio->Settings->Build, Execution, Deployment->Build Tools->Gradle

 */


public class MainActivity extends AppCompatActivity {

    private TextView characterName; // displays character's name

    private ImageView characterImage; // displays character's image

    private Button selectBtn; // button to enter character select

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);             // link to Main activity XML

        /*
        initialize UI elements
         */

        characterName = findViewById(R.id.characterName_main);

        characterImage = findViewById(R.id.characterImage_main);

        selectBtn = findViewById(R.id.toCharacterSelect);

        /*
        extract data into this activity from other activity
         */
        Bundle extras = getIntent().getExtras();
        if (extras == null) { // no data returned yet, original display
            characterName.setText("No character selected");
        } else { // data is returned, display chosen character and their name
            int resId = extras.getInt("CHARACTER");
            String characterName_string = "Character: " + getResources().getResourceEntryName(resId);
            characterImage.setImageResource(resId);
            characterName.setText(characterName_string);
        }

        /*
        click listener on character selection button to transfer activities
         */
        selectBtn.setOnClickListener(new View.OnClickListener(){

            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, CharacterSelectActivity.class);
                startActivity(intent);
            }
        });

    }
}