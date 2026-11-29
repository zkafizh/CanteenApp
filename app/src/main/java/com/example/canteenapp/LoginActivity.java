package com.example.canteenapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;


import com.google.android.material.textfield.TextInputLayout;

import java.util.Locale;

public class LoginActivity extends BaseActivity {

    private EditText etEmail, etPassword;
    private TextInputLayout tilEmail, tilPassword;
    private Button btnLogin;
    private TextView tvRegister;
    private CheckBox cbRemember;
    private DatabaseHelper db;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        db = new DatabaseHelper(this);
        session = new SessionManager(this);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);
        cbRemember = findViewById(R.id.cbRemember);

        String prefill = getIntent().getStringExtra("EMAIL");
        if (TextUtils.isEmpty(prefill)) prefill = session.getLastEmail();
        if (!TextUtils.isEmpty(prefill)) etEmail.setText(prefill);
        cbRemember.setChecked(session.getRememberedEmail() != null);

        btnLogin.setOnClickListener(v -> attemptLogin());
        etPassword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin();
                return true;
            }
            return false;
        });

        tvRegister.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        String email = intent.getStringExtra("EMAIL");
        if (!TextUtils.isEmpty(email)) {
            etEmail.setText(email);
            etPassword.setText("");
            tilPassword.setError(null);
        }
    }

    private void attemptLogin() {
        tilEmail.setError(null);
        tilPassword.setError(null);
        String email = etEmail.getText().toString().trim().toLowerCase(Locale.ROOT);
        String password = etPassword.getText().toString();

        if (TextUtils.isEmpty(email)) {
            tilEmail.setError(getString(R.string.error_required));
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError(getString(R.string.error_invalid_email));
            return;
        }
        if (TextUtils.isEmpty(password)) {
            tilPassword.setError(getString(R.string.error_required));
            return;
        }

        if (db.checkUser(email, password)) {
            session.login(email, cbRemember.isChecked());
            CartSession.setOwner(email);

            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            intent.putExtra("USER_EMAIL", email);
            intent.putExtra("USER_NAME", db.getUsername(email));
            intent.putExtra("USER_ROLE", db.getUserRole(email));
            startActivity(intent);
            finish();
        } else {
            tilPassword.setError(getString(R.string.error_invalid_credentials));
            etPassword.requestFocus();
        }
    }
}
