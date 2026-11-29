package com.example.canteenapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;

import androidx.appcompat.app.AppCompatActivity;

public class SplashScreenActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 1500;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        DatabaseHelper db = new DatabaseHelper(this);
        String rememberedEmail = new SessionManager(this).getRememberedEmail();
        boolean canAutoLogin = !TextUtils.isEmpty(rememberedEmail)
                && db.getUserId(rememberedEmail) != -1;
        String email = rememberedEmail;
        db.close();

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (isFinishing() || isDestroyed()) return;
            Intent intent;
            if (canAutoLogin) {
                intent = new Intent(SplashScreenActivity.this, MainActivity.class);
                intent.putExtra("USER_EMAIL", email);
            } else {
                intent = new Intent(SplashScreenActivity.this, LoginActivity.class);
            }
            startActivity(intent);
            finish();
        }, SPLASH_DELAY_MS);
    }
}
