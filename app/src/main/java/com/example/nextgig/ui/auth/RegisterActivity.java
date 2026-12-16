package com.example.nextgig.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.nextgig.R;
import com.example.nextgig.data.AuthRepository;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class RegisterActivity extends AppCompatActivity {

    private static final String TAG = "NextGigAuth";
    private TextInputEditText etDisplayName, etEmail, etPassword, etConfirmPassword;
    private RadioGroup rgRoles;
    private MaterialButton btnRegister;
    private ProgressBar progressBar;
    private TextView tvLoginPrompt;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etDisplayName = findViewById(R.id.etDisplayName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        rgRoles = findViewById(R.id.rgRoles);
        btnRegister = findViewById(R.id.btnRegister);
        progressBar = findViewById(R.id.progressBar);
        tvLoginPrompt = findViewById(R.id.tvLoginPrompt);

        btnRegister.setOnClickListener(v -> performRegistration());

        tvLoginPrompt.setOnClickListener(v -> {
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void performRegistration() {
        if (progressBar.getVisibility() == View.VISIBLE) {
            Log.w(TAG, "performRegistration() ignored: registration already in progress.");
            return;
        }

        String displayName = etDisplayName.getText() != null ? etDisplayName.getText().toString().trim() : "";
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        // Do not trim password
        String password = etPassword.getText() != null ? etPassword.getText().toString() : "";
        String confirmPassword = etConfirmPassword.getText() != null ? etConfirmPassword.getText().toString() : "";

        if (displayName.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, R.string.error_empty_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            Toast.makeText(this, R.string.error_password_length, Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, R.string.error_password_mismatch, Toast.LENGTH_SHORT).show();
            return;
        }

        String role = "public";
        int checkedId = rgRoles.getCheckedRadioButtonId();
        if (checkedId == R.id.rbMusician) {
            role = "musician";
        } else if (checkedId == R.id.rbVenue) {
            role = "venue_owner";
        }

        Log.d(TAG, "performRegistration() initiated for display name: " + displayName + ", email: " + email + ", role: " + role);
        setLoading(true);

        AuthRepository.getInstance().register(displayName, email, password, role, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess() {
                Log.d(TAG, "RegisterActivity AuthCallback.onSuccess() received.");
                runOnUiThread(() -> {
                    setLoading(false);
                    Toast.makeText(RegisterActivity.this, R.string.registration_success, Toast.LENGTH_SHORT).show();
                    finish();
                });
            }

            @Override
            public void onError(String errorMessage) {
                Log.e(TAG, "RegisterActivity AuthCallback.onError() received with message: " + errorMessage);
                runOnUiThread(() -> {
                    setLoading(false);
                    Toast.makeText(RegisterActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void setLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        btnRegister.setEnabled(!isLoading);
        etDisplayName.setEnabled(!isLoading);
        etEmail.setEnabled(!isLoading);
        etPassword.setEnabled(!isLoading);
        etConfirmPassword.setEnabled(!isLoading);
    }
}
