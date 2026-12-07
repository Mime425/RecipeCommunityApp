package com.example.androidproject;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import model.User;

public class RegisterActivity extends AppCompatActivity
{
    EditText editUsername;
    EditText editEmail;
    EditText editPassword;
    EditText editConfirmPassword;

    Button btnRegister;
    Button btnBack;

    FirebaseAuth firebaseAuth;
    DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Connect to Firebase
        firebaseAuth = FirebaseAuth.getInstance();

        databaseReference = FirebaseDatabase.getInstance(
                "https://recipecommunityapp-default-rtdb.firebaseio.com"
        ).getReference("users");

        // Get the input fields
        editUsername = findViewById(R.id.editUsername);
        editEmail = findViewById(R.id.editEmail);
        editPassword = findViewById(R.id.editPassword);
        editConfirmPassword = findViewById(R.id.editConfirmPassword);

        // Connect the buttons
        btnRegister = findViewById(R.id.btnRegister);
        btnBack = findViewById(R.id.btnBack);

        btnRegister.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                registerUser(v);
            }
        });

        // Go back to the login page
        btnBack.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                finish();
            }
        });
    }

    private void registerUser(View v)
    {
        // Get the information entered by the user
        String username = editUsername.getText().toString().trim();
        String email = editEmail.getText().toString().trim();
        String password = editPassword.getText().toString();
        String confirmPassword = editConfirmPassword.getText().toString();

        // Make sure all fields are filled in
        if (username.isEmpty() || email.isEmpty() ||
                password.isEmpty() || confirmPassword.isEmpty())
        {
            Snackbar.make(v, "Please fill in all fields",
                    Snackbar.LENGTH_SHORT).show();
            return;
        }

        // Check if both passwords match
        if (!password.equals(confirmPassword))
        {
            Snackbar.make(v, "Passwords do not match",
                    Snackbar.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6)
        {
            Snackbar.make(v, "Password must have at least 6 characters",
                    Snackbar.LENGTH_SHORT).show();
            return;
        }

        // Prevent the user from registering twice
        btnRegister.setEnabled(false);
        btnBack.setEnabled(false);

        // Create the new account
        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task ->
                {
                    if (task.isSuccessful())
                    {
                        FirebaseUser firebaseUser =
                                firebaseAuth.getCurrentUser();

                        if (firebaseUser != null)
                        {
                            String id = firebaseUser.getUid();

                            User user = new User(
                                    id, username, email, "user");

                            // Save the user in the database
                            databaseReference.child(id).setValue(user)
                                    .addOnCompleteListener(saveTask ->
                                    {
                                        if (saveTask.isSuccessful())
                                        {
                                            Toast.makeText(
                                                    RegisterActivity.this,
                                                    "Account created successfully!",
                                                    Toast.LENGTH_SHORT
                                            ).show();

                                            // Go back to the login page
                                            firebaseAuth.signOut();
                                            finish();
                                        }
                                        else
                                        {
                                            firebaseAuth.signOut();

                                            btnRegister.setEnabled(true);
                                            btnBack.setEnabled(true);

                                            Snackbar.make(v,
                                                    "Account created but profile could not be saved. Please contact support.",
                                                    Snackbar.LENGTH_LONG).show();
                                        }
                                    });
                        }
                        else
                        {
                            btnRegister.setEnabled(true);
                            btnBack.setEnabled(true);

                            Snackbar.make(v, "Could not retrieve user",
                                    Snackbar.LENGTH_LONG).show();
                        }
                    }
                    else
                    {
                        btnRegister.setEnabled(true);
                        btnBack.setEnabled(true);

                        Snackbar.make(v, "Registration failed",
                                Snackbar.LENGTH_LONG).show();
                    }
                });
    }
}