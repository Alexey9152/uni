package com.example.lab8temperature;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        View logo = findViewById(R.id.ivLogo);
        ObjectAnimator pulseX = ObjectAnimator.ofFloat(logo, View.SCALE_X, 1f, 1.15f);
        ObjectAnimator pulseY = ObjectAnimator.ofFloat(logo, View.SCALE_Y, 1f, 1.15f);
        for (ObjectAnimator animator : new ObjectAnimator[]{pulseX, pulseY}) {
            animator.setDuration(900);
            animator.setRepeatCount(ObjectAnimator.INFINITE);
            animator.setRepeatMode(ObjectAnimator.REVERSE);
        }
        AnimatorSet pulse = new AnimatorSet();
        pulse.playTogether(pulseX, pulseY);
        pulse.start();

        View title = findViewById(R.id.tvTitle);
        View converterButton = findViewById(R.id.btnConverter);
        View aboutButton = findViewById(R.id.btnAbout);
        title.setAlpha(0f);
        converterButton.setAlpha(0f);
        aboutButton.setAlpha(0f);
        title.animate().alpha(1f).setDuration(600).start();
        converterButton.animate().alpha(1f).setStartDelay(300).setDuration(600).start();
        aboutButton.animate().alpha(1f).setStartDelay(500).setDuration(600).start();

        converterButton.setOnClickListener(v ->
                startActivity(new Intent(this, ConverterActivity.class)));

        aboutButton.setOnClickListener(v ->
                startActivity(new Intent(this, AboutActivity.class)));
    }
}
