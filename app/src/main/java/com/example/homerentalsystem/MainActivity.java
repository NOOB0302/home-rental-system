package com.example.homerentalsystem;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.TextView;

public class MainActivity extends AppCompatActivity {

    //widget
    Button start;
    TextView welcome;

    Animation animate_btn,animate_txt;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        getSupportActionBar().hide();

        start = findViewById(R.id.start);
        welcome = findViewById(R.id.welcome);

        //now let's add the animation
        animate_btn = AnimationUtils.loadAnimation(this,R.anim.get);
        animate_txt = AnimationUtils.loadAnimation(this,R.anim.welcome);

        start.setAnimation(animate_btn);

        //let's create animation for text view
        welcome.setAnimation(animate_txt);


        start.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent = new Intent(MainActivity.this,SignUpActivity.class);
                startActivity(intent);
                finish();
            }
        });



    }
}