package com.example.canteenapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Locale;

public class RegisterActivity extends BaseActivity {

    private EditText etFullName, etUsername, etEmail, etPassword;
    private TextInputLayout tilFullName, tilUsername, tilEmail, tilPassword;
    private Spinner spinnerRole;
    private CheckBox cbAgree;
    private Button btnRegister;
    private SeekBar seekSpice;
    private TextView tvSpiceValue;
    private DatabaseHelper db;

    private String selectedRole = "Student";
    private int spiceLevel = 5;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        db = new DatabaseHelper(this);

        etFullName = findViewById(R.id.etFullName);
        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        tilFullName = findViewById(R.id.tilFullName);
        tilUsername = findViewById(R.id.tilUsername);
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        spinnerRole = findViewById(R.id.spinnerRole);
        cbAgree = findViewById(R.id.cbAgree);
        btnRegister = findViewById(R.id.btnRegister);
        seekSpice = findViewById(R.id.seekSpice);
        tvSpiceValue = findViewById(R.id.tvSpiceValue);

        String[] roles = {"Student", "Staff", "Lecturer"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, roles);
        spinnerRole.setAdapter(adapter);
        spinnerRole.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                selectedRole = roles[pos];
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedRole = "Student";
            }
        });

        spiceLevel = seekSpice.getProgress() + 1;
        updateSpiceLabel();
        seekSpice.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                spiceLevel = progress + 1;
                updateSpiceLabel();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        });

        TextView tvTermsLink = findViewById(R.id.tvTermsLink);
        tvTermsLink.setOnClickListener(v -> showTermsDialog());

        btnRegister.setOnClickListener(v -> attemptRegister());
        TextView tvLogin = findViewById(R.id.tvLogin);
        tvLogin.setOnClickListener(v -> finish());
    }

    private void updateSpiceLabel() {
        tvSpiceValue.setText(getString(R.string.spice_level_value, spiceLevel));
    }

    private void showTermsDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.terms_title)
                .setMessage(R.string.terms_body)
                .setPositiveButton(R.string.terms_close, null)
                .show();
    }

    private void attemptRegister() {
        tilFullName.setError(null);
        tilUsername.setError(null);
        tilEmail.setError(null);
        tilPassword.setError(null);

        String fullName = etFullName.getText().toString().trim();
        String username = etUsername.getText().toString().trim();
        String email = etEmail.getText().toString().trim().toLowerCase(Locale.ROOT);
        String password = etPassword.getText().toString();

        if (TextUtils.isEmpty(fullName)) {
            tilFullName.setError(getString(R.string.error_required));
            return;
        }
        if (username.length() < 3) {
            tilUsername.setError(getString(R.string.error_username_short));
            return;
        }
        if (TextUtils.isEmpty(email)) {
            tilEmail.setError(getString(R.string.error_required));
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError(getString(R.string.error_invalid_email));
            return;
        }
        if (password.length() < 6) {
            tilPassword.setError(getString(R.string.error_password_short));
            return;
        }
        if (!cbAgree.isChecked()) {
            Toast.makeText(this, R.string.msg_agree_terms, Toast.LENGTH_SHORT).show();
            return;
        }
        if (db.emailExists(email)) {
            tilEmail.setError(getString(R.string.error_email_exists));
            return;
        }

        long result = db.registerUser(fullName, username, email,
                password, selectedRole, spiceLevel);

        if (result != -1) {
            Toast.makeText(this, R.string.msg_register_success, Toast.LENGTH_SHORT).show();
            SessionManager session = new SessionManager(this);
            session.logout();
            session.setLastEmail(email);

            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            intent.putExtra("EMAIL", email);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, R.string.msg_register_fail, Toast.LENGTH_SHORT).show();
        }
    }
}
