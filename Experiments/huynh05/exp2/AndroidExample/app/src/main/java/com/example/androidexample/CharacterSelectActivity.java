package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

public class CharacterSelectActivity extends AppCompatActivity {

    private TextView characterName; // display character's name

    private ImageButton up; // button to traverse upward in character stream

    private ImageButton down; // button to traverse downward in character stream

    private Button backBtn; // button to apply changes and return to main screen

    private ImageView characterImage; // display character's image

    private String[] characters; // holds the names and file names of current characters from res/drawables

    private int characterIndex; // index to track which character to view


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_character_selector);

        characters = new String[]{"corbyn", "cole", "abby", "anna"}; // initialize string array of characters

        /*
        initialize UI elements
         */

        characterName = findViewById(R.id.characterName_select);

        up = findViewById(R.id.up);

        down = findViewById(R.id.down);

        backBtn = findViewById(R.id.backBtn);

        characterImage = findViewById(R.id.characterImage_select);

        up.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                setCharacterIndex(false);
                characterImage.setImageResource(getResId(characterIndex));
                characterName.setText(characters[characterIndex]);
            }
        });

        down.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                setCharacterIndex(true);
                characterImage.setImageResource(getResId(characterIndex));
                characterName.setText(characters[characterIndex]);
            }
        });

        backBtn.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                Intent intent = new Intent(CharacterSelectActivity.this, MainActivity.class);
                intent.putExtra("CHARACTER", getResId(characterIndex));
                startActivity(intent);
            }
        });

    }

    /**
     * makes sure that character index does not come out of bounds
     * @param direction true if downwards, false if upwards
     */
    private void setCharacterIndex(boolean direction){
        if (direction) { // increment or decrement based off direction
            characterIndex++;
        } else {
            characterIndex--;
        }
        if (characterIndex < 0) { // check if new index is out of bounds of array length
            characterIndex = characters.length - 1;
        } else if (characterIndex >= characters.length) {
            characterIndex = 0;
        }
    }

    /**
     * returns the int resId of an image from drawables
     * @param index index of character in characters[]
     * @return
     */
    private int getResId(int index) {
        return getResources().getIdentifier(characters[index], "drawable", getPackageName());
    }
}