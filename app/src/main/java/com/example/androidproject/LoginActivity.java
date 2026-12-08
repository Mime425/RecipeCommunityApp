package com.example.androidproject;

import android.os.Bundle;
import android.content.Intent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.android.material.snackbar.Snackbar;

public class LoginActivity extends AppCompatActivity
{
    EditText editEmail;
    EditText editPassword;

    Button btnLogin;
    Button btnRegister;

    FirebaseAuth firebaseAuth;
    public static String loggedInUser = "";
    public static String loggedInUid = "";
    DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Connect to Firebase
        firebaseAuth = FirebaseAuth.getInstance();

        databaseReference = FirebaseDatabase.getInstance(
                "https://recipecommunityapp-default-rtdb.firebaseio.com"
        ).getReference("users");

        // Get the input fields
        editEmail = findViewById(R.id.editEmail);
        editPassword = findViewById(R.id.editPassword);

        // Connect the buttons
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);

        // Check if the user is already logged in
        if (firebaseAuth.getCurrentUser() != null)
        {
            checkUserRole();
            return;
        }

        // Log in to an existing account
        btnLogin.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                String email = editEmail.getText().toString().trim();
                String password = editPassword.getText().toString();

                // Make sure both fields are filled in
                if (email.isEmpty() || password.isEmpty())
                {
                    Snackbar.make(v, "Please fill in all fields",
                            Snackbar.LENGTH_SHORT).show();

                    return;
                }

                btnLogin.setEnabled(false);
                btnRegister.setEnabled(false);

                // Verify the email and password
                firebaseAuth.signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener(task ->
                        {
                            if (task.isSuccessful())
                            {
                                checkUserRole();
                            }
                            else
                            {
                                btnLogin.setEnabled(true);
                                btnRegister.setEnabled(true);

                                Snackbar.make(v,
                                        "Login failed. Check your email and password.",
                                        Snackbar.LENGTH_LONG).show();
                            }
                        });
            }
        });

        // Open the registration page
        btnRegister.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                Intent intent = new Intent(
                        LoginActivity.this,
                        RegisterActivity.class);

                startActivity(intent);
            }
        });
    }

    // Check the role of the logged in user
    private void checkUserRole()
    {
        if (firebaseAuth.getCurrentUser() == null)
        {
            return;
        }

        btnLogin.setEnabled(false);
        btnRegister.setEnabled(false);

        String id = firebaseAuth.getCurrentUser().getUid();

        // Get the user's role from the database
        databaseReference.child(id).child("role").get()
                .addOnCompleteListener(task ->
                {
                    if (task.isSuccessful())
                    {
                        String role = task.getResult().getValue(String.class);

                        Intent intent;

                        // Open the correct page depending on the role
                        if ("admin".equals(role))
                        {
                            intent = new Intent(
                                    LoginActivity.this,
                                    AdminActivity.class);
                        }
                        else
                        {
                            intent = new Intent(
                                    LoginActivity.this,
                                    MainActivity.class);
                        }

                        startActivity(intent);
                        finish();
                    }
                    else
                    {
                        // Log out if the role could not be retrieved
                        firebaseAuth.signOut();

                        btnLogin.setEnabled(true);
                        btnRegister.setEnabled(true);

                        Snackbar.make(btnLogin,
                                "Could not retrieve user information",
                                Snackbar.LENGTH_LONG).show();
                    }
                });
    }
}