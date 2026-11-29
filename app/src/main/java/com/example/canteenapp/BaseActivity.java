package com.example.canteenapp;

import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

/**
 * AppCompatActivity that draws edge-to-edge and keeps content clear of the
 * system bars and the on-screen keyboard. Screens with an AppBarLayout
 * (R.id.appBar) paint the status bar area with the app bar background.
 */
public abstract class BaseActivity extends AppCompatActivity {

    @Override
    public void setContentView(int layoutResID) {
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        super.setContentView(layoutResID);
        applyWindowInsets();
    }

    private void applyWindowInsets() {
        View content = findViewById(android.R.id.content);
        View appBar = findViewById(R.id.appBar);
        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(getWindow(), content);

        if (appBar != null) {
            controller.setAppearanceLightStatusBars(false);
            ViewCompat.setOnApplyWindowInsetsListener(appBar, (view, insets) -> {
                Insets statusBars = insets.getInsets(WindowInsetsCompat.Type.statusBars());
                view.setPadding(statusBars.left, statusBars.top, statusBars.right, 0);
                return insets;
            });
        } else {
            controller.setAppearanceLightStatusBars(true);
        }

        controller.setAppearanceLightNavigationBars(true);

        ViewCompat.setOnApplyWindowInsetsListener(content, (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            int bottom = Math.max(bars.bottom, ime.bottom);
            if (appBar != null) {
                view.setPadding(0, 0, 0, bottom);
            } else {
                view.setPadding(bars.left, bars.top, bars.right, bottom);
            }
            return insets;
        });

        ViewCompat.requestApplyInsets(content);
    }
}
