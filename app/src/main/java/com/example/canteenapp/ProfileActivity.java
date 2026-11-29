package com.example.canteenapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.TextView;

import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.Locale;

public class ProfileActivity extends BaseActivity {

    private TextView tvAvatar, tvName, tvEmail, tvRole, tvSpice;
    private LinearProgressIndicator spiceBar;
    private DatabaseHelper db;
    private String userEmail;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.profile_title);
        }

        db = new DatabaseHelper(this);
        session = new SessionManager(this);
        userEmail = getIntent().getStringExtra("USER_EMAIL");
        if (TextUtils.isEmpty(userEmail)) userEmail = CartSession.getOwner();

        if (TextUtils.isEmpty(userEmail) || db.getUserId(userEmail) == -1) {
            goToLogin();
            return;
        }

        tvAvatar = findViewById(R.id.tvAvatar);
        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        tvRole = findViewById(R.id.tvRole);
        tvSpice = findViewById(R.id.tvSpice);
        spiceBar = findViewById(R.id.spiceBar);
        MaterialButton btnLogout = findViewById(R.id.btnLogout);

        loadProfile();

        btnLogout.setOnClickListener(v -> new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.logout_confirm_title)
                .setMessage(R.string.logout_confirm_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.btn_logout_confirm, (dialog, which) -> logout())
                .show());
    }

    private void loadProfile() {
        String name = db.getUsername(userEmail);
        String role = db.getUserRole(userEmail);
        int spiceLevel = db.getSpiceLevel(userEmail);

        tvAvatar.setText(initials(name));
        tvName.setText(name != null ? name : getString(R.string.not_available));
        tvEmail.setText(userEmail);
        tvRole.setText(role != null ? role : getString(R.string.role_student));
        tvSpice.setText(getString(R.string.profile_spice_value, spiceLevel));
        spiceBar.setProgressCompat(spiceLevel, true);
    }

    private String initials(String name) {
        if (TextUtils.isEmpty(name)) return "?";
        String[] parts = name.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (!part.isEmpty()) {
                sb.append(part.substring(0, 1).toUpperCase(Locale.getDefault()));
                if (sb.length() == 2) break;
            }
        }
        return sb.length() == 0 ? "?" : sb.toString();
    }

    private void logout() {
        session.logout();
        CartSession.clear();
        CartSession.setOwner(null);
        goToLogin();
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
