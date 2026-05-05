package com.example.clubregistration.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.clubregistration.MainActivity;
import com.example.clubregistration.databinding.ActivityLoginBinding;
import com.google.firebase.auth.FirebaseAuth;
import androidx.core.view.WindowCompat;

public class LoginActivity extends AppCompatActivity {
    private ActivityLoginBinding binding;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();

        binding.loginBtn.setOnClickListener(v -> {
            String email = binding.email.getText().toString().trim();
            String password = binding.password.getText().toString().trim();

            // Reset errors
            binding.emailLayout.setError(null);
            binding.passwordLayout.setError(null);

            if (email.isEmpty()) {
                binding.emailLayout.setError("Email is required");
                return;
            }
            if (password.isEmpty()) {
                binding.passwordLayout.setError("Password is required");
                return;
            }

            setLoading(true);

            mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    setLoading(false);
                    if (task.isSuccessful()) {
                        startActivity(new Intent(LoginActivity.this, MainActivity.class));
                        finish();
                    } else {
                        Toast.makeText(LoginActivity.this, "Error: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
        });

        binding.forgotPassword.setOnClickListener(v -> {
            String email = binding.email.getText().toString().trim();
            if (email.isEmpty()) {
                binding.emailLayout.setError("Enter your email to reset password");
                return;
            }
            mAuth.sendPasswordResetEmail(email)
                .addOnSuccessListener(aVoid -> Toast.makeText(this, "Reset link sent to " + email, Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        });

        binding.registerLink.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    private void setLoading(boolean isLoading) {
        binding.loginBtn.setEnabled(!isLoading);
        binding.loginBtn.setText(isLoading ? "" : "Login");
        binding.loginProgress.setVisibility(isLoading ? android.view.View.VISIBLE : android.view.View.GONE);
    }
}
