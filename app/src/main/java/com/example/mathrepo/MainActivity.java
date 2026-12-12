package com.example.mathrepo;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;

import com.example.mathrepo.data.QuestionRepository;
import com.example.mathrepo.database.DatabaseHelper;
import com.example.mathrepo.databinding.ActivityMainBinding;
import com.example.mathrepo.model.Topic;
import com.example.mathrepo.ui.ScreenInsets;
import com.example.mathrepo.ui.DesignText;
import com.example.mathrepo.ui.MenuDesignScale;
import com.example.mathrepo.ui.ThemePreference;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class MainActivity extends AppCompatActivity {
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private ActivityMainBinding binding;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ScreenInsets.apply(this, binding.getRoot());
        binding.getRoot().addOnLayoutChangeListener((view, left, top, right, bottom,
                oldLeft, oldTop, oldRight, oldBottom) -> {
            int height = bottom - top;
            if (height > 0 && height != oldBottom - oldTop) resizeMenu(height);
        });
        ViewCompat.setAccessibilityHeading(binding.menuTitle, true);
        DesignText.apply(binding.menuTitle, R.string.choose_topic);
        DesignText.apply(binding.menuSubtitle, R.string.welcome_subtitle);
        DesignText.apply(binding.quadratics, R.string.topic_quadratics);
        DesignText.scriptFace(binding.logarithms);
        DesignText.scriptFace(binding.comingSoon);
        boolean dark = ThemePreference.isDark(this);
        binding.themeToggle.setImageResource(dark ? R.drawable.ic_sun : R.drawable.ic_moon);
        binding.themeToggle.setContentDescription(getString(
                dark ? R.string.enable_light_theme : R.string.enable_dark_theme));
        binding.themeToggle.setTooltipText(binding.themeToggle.getContentDescription());
        binding.themeToggle.setOnClickListener(v -> ThemePreference.toggle(this));
        binding.about.setOnClickListener(v -> startActivity(new Intent(this, AboutActivity.class)));
        binding.logarithms.setEnabled(false);
        binding.powers.setEnabled(false);
        binding.trigonometry.setEnabled(false);
        binding.quadratics.setEnabled(false);
        worker.execute(this::loadTopics);
    }

    private void resizeMenu(int viewportHeightPx) {
        float density = getResources().getDisplayMetrics().density;
        float workAreaDp = MenuDesignScale.workAreaHeightDp(viewportHeightPx / density);
        int shortHeight = tileHeight(MenuDesignScale.SHORT_TILE_PX, workAreaDp, density);
        int geometryHeight = tileHeight(MenuDesignScale.GEOMETRY_TILE_PX, workAreaDp, density);
        int rowGap = pixelHeight(MenuDesignScale.ROW_GAP_PX, workAreaDp, density);

        setTileHeight(binding.logarithms, shortHeight);
        setTileHeight(binding.powers, shortHeight);
        setTileHeight(binding.trigonometry, shortHeight);
        binding.geometryCard.setMinimumHeight(geometryHeight);
        setTileHeight(binding.comingSoon, shortHeight);
        // Sum the rounded right-side heights so the two bottom columns align exactly.
        setTileHeight(binding.quadratics, geometryHeight + rowGap + shortHeight);

        setTopMargin(binding.firstTopicRow,
                pixelHeight(MenuDesignScale.HEADER_GAP_PX, workAreaDp, density));
        setTopMargin(binding.trigonometry, rowGap);
        setTopMargin(binding.lowerTopicRow, rowGap);
        setTopMargin(binding.comingSoon, rowGap);
    }

    private static int pixelHeight(int designPx, float workAreaDp, float density) {
        return Math.round(MenuDesignScale.pxToDp(designPx, workAreaDp) * density);
    }

    private static int tileHeight(int designPx, float workAreaDp, float density) {
        return Math.max(Math.round(MenuDesignScale.MIN_TOUCH_HEIGHT_DP * density),
                pixelHeight(designPx, workAreaDp, density));
    }

    private static void setTileHeight(TextView tile, int heightPx) {
        // Both View and TextView can retain the original XML minimum.
        tile.setMinimumHeight(heightPx);
        tile.setMinHeight(heightPx);
    }

    private static void setTopMargin(View view, int marginPx) {
        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
        if (params.topMargin != marginPx) {
            params.topMargin = marginPx;
            view.setLayoutParams(params);
        }
    }

    private void loadTopics() {
        try (DatabaseHelper helper = new DatabaseHelper(getApplicationContext())) {
            List<Topic> topics = new QuestionRepository(helper).getTopics();
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                binding.menuError.setVisibility(topics.isEmpty() ? View.VISIBLE : View.GONE);
                for (Topic topic : topics) bindTopic(topic);
            });
        } catch (RuntimeException error) {
            Log.e("Mathrepo", "Could not read the topics", error);
            runOnUiThread(() -> {
                if (!isFinishing() && !isDestroyed()) binding.menuError.setVisibility(View.VISIBLE);
            });
        }
    }

    private void bindTopic(Topic topic) {
        TextView tile;
        switch (topic.getId()) {
            case 1: tile = binding.logarithms; break;
            case 2: tile = binding.powers; break;
            case 3: tile = binding.trigonometry; break;
            case 4: tile = binding.quadratics; break;
            case 5: tile = binding.geometry; break;
            default: return;
        }
        tile.setEnabled(topic.isAvailable());
        if (!topic.isAvailable()) return;
        tile.setFocusable(true);
        tile.setOnClickListener(v -> {
            Intent intent = new Intent(this, TaskActivity.class);
            intent.putExtra(TaskActivity.EXTRA_TOPIC_ID, topic.getId());
            startActivity(intent);
        });
    }

    @Override protected void onDestroy() {
        worker.shutdownNow();
        super.onDestroy();
    }
}
