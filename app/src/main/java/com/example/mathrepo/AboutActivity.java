package com.example.mathrepo;

import android.os.Bundle;
import android.text.method.LinkMovementMethod;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;

import com.example.mathrepo.databinding.ActivityAboutBinding;
import com.example.mathrepo.ui.ScreenInsets;
import com.example.mathrepo.ui.DesignText;

public final class AboutActivity extends AppCompatActivity {
    private ActivityAboutBinding binding;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        binding = ActivityAboutBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ScreenInsets.apply(this, binding.getRoot());
        ViewCompat.setAccessibilityHeading(binding.authorHeading, true);
        ViewCompat.setAccessibilityHeading(binding.appHeading, true);
        DesignText.scriptFace(binding.authorFirstName);
        binding.linkTextView.setMovementMethod(LinkMovementMethod.getInstance());
        binding.aboutVersion.setText(getString(R.string.about_version_format, BuildConfig.VERSION_NAME));
        binding.back.setOnClickListener(v -> finish());
    }
}
