package com.example.mathrepo;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mathrepo.databinding.ActivityAboutBinding;
import com.example.mathrepo.ui.ScreenInsets;

public final class AboutActivity extends AppCompatActivity {
    private ActivityAboutBinding binding;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        binding = ActivityAboutBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ScreenInsets.apply(this, binding.getRoot());
        binding.back.setOnClickListener(v -> finish());
    }
}
