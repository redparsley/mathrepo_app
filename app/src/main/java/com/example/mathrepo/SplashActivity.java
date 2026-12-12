package com.example.mathrepo;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mathrepo.databinding.ActivitySplashBinding;
import com.example.mathrepo.ui.ScreenInsets;
import com.example.mathrepo.ui.DesignText;

public final class SplashActivity extends AppCompatActivity {
    private ActivitySplashBinding binding;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable openMenu = () -> {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    };

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ScreenInsets.apply(this, binding.getRoot());
        DesignText.apply(binding.welcomeSubtitle, R.string.welcome_subtitle);
    }

    @Override protected void onStart() {
        super.onStart();
        handler.postDelayed(openMenu, 1000);
    }

    @Override protected void onStop() {
        handler.removeCallbacks(openMenu);
        super.onStop();
    }
}
