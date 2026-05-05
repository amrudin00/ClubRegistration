package com.example.clubregistration.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.clubregistration.MainActivity;
import com.example.clubregistration.databinding.ActivityRegisterBinding;
import com.example.clubregistration.models.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import androidx.core.view.WindowCompat;

public class RegisterActivity extends AppCompatActivity {
    private ActivityRegisterBinding binding;
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        // Role is now fixed to STUDENT for registration

        binding.registerBtn.setOnClickListener(v -> {
            String name = binding.name.getText().toString().trim();
            String email = binding.email.getText().toString().trim();
            String password = binding.password.getText().toString().trim();
            String roleStr = "STUDENT";

            // Reset errors
            binding.nameLayout.setError(null);
            binding.emailLayout.setError(null);
            binding.passwordLayout.setError(null);

            if (name.isEmpty()) {
                binding.nameLayout.setError("Name is required");
                return;
            }
            if (email.isEmpty()) {
                binding.emailLayout.setError("Email is required");
                return;
            }
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                binding.emailLayout.setError("Valid email is required");
                return;
            }
            if (password.length() < 6) {
                binding.passwordLayout.setError("Password must be at least 6 characters");
                return;
            }

            setLoading(true);

            mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        String uid = mAuth.getCurrentUser().getUid();
                        User.Role role = User.Role.valueOf(roleStr);
                        User user = new User(uid, name, email, role);

                        mDatabase.child("users").child(uid).setValue(user)
                            .addOnSuccessListener(aVoid -> {
                                setLoading(false);
                                mAuth.signOut();
                                Toast.makeText(RegisterActivity.this, "Registration successful! Please login.", Toast.LENGTH_LONG).show();
                                startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
                                finish();
                            })
                            .addOnFailureListener(e -> {
                                setLoading(false);
                                Toast.makeText(RegisterActivity.this, "Error saving data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                    } else {
                        setLoading(false);
                        Toast.makeText(RegisterActivity.this, "Registration failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
        });

        binding.loginLink.setOnClickListener(v -> {
            finish();
        });
    }

    private void setLoading(boolean isLoading) {
        binding.registerBtn.setEnabled(!isLoading);
        binding.registerBtn.setText(isLoading ? "" : "Create Account");
        binding.registerProgress.setVisibility(isLoading ? android.view.View.VISIBLE : android.view.View.GONE);
    }
}
