package com.example.androidproject;

import android.os.Bundle;
import android.content.Intent;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.DataSnapshot;

public class AdminActivity extends AppCompatActivity
{
    TextView txtWelcome;
    TextView txtUserCount;

    Button btnViewUsers;
    Button btnManageRecipes;
    Button btnLogout;

    FirebaseAuth firebaseAuth;
    DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        // Connect to Firebase
        firebaseAuth = FirebaseAuth.getInstance();

        databaseReference = FirebaseDatabase.getInstance(
                "https://recipecommunityapp-default-rtdb.firebaseio.com"
        ).getReference("users");

        // Connect the widgets
        txtWelcome = findViewById(R.id.txtWelcome);
        txtUserCount = findViewById(R.id.txtUserCount);

        btnViewUsers = findViewById(R.id.btnViewUsers);
        btnManageRecipes = findViewById(R.id.btnManageRecipes);
        btnLogout = findViewById(R.id.btnLogout);

        // Disable admin buttons until the role is verified
        btnViewUsers.setEnabled(false);
        btnManageRecipes.setEnabled(false);

        // Check the current account
        checkAdmin();

        // Display the registered users
        btnViewUsers.setOnClickListener(v ->
        {
            viewUsers();
        });

        // Log out of the admin account
        btnLogout.setOnClickListener(v ->
        {
            logout();
        });
    }

    private void checkAdmin()
    {
        // Make sure the user is logged in
        if (firebaseAuth.getCurrentUser() == null)
        {
            logout();
            return;
        }

        String id = firebaseAuth.getCurrentUser().getUid();

        // Get the role of the current user
        databaseReference.child(id).get()
                .addOnCompleteListener(task ->
                {
                    if (task.isSuccessful())
                    {
                        DataSnapshot snapshot = task.getResult();

                        String role = snapshot.child("role")
                                .getValue(String.class);

                        String username = snapshot.child("username")
                                .getValue(String.class);

                        if ("admin".equals(role))
                        {
                            txtWelcome.setText("Welcome, " + username);

                            btnViewUsers.setEnabled(true);

                            countUsers();
                        }
                        else
                        {
                            Toast.makeText(this,
                                    "Access denied",
                                    Toast.LENGTH_SHORT).show();

                            logout();
                        }
                    }
                    else
                    {
                        Toast.makeText(this,
                                "Could not verify account",
                                Toast.LENGTH_SHORT).show();

                        logout();
                    }
                });
    }

    private void countUsers()
    {
        // Get the number of registered users
        databaseReference.get()
                .addOnCompleteListener(task ->
                {
                    if (task.isSuccessful())
                    {
                        long count = task.getResult().getChildrenCount();

                        txtUserCount.setText(
                                "Registered users: " + count);
                    }
                    else
                    {
                        // Display the Firebase error
                        String error = task.getException() != null
                                ? task.getException().getMessage()
                                : "Unknown error";

                        txtUserCount.setText("Error: " + error);
                    }
                });
    }

    private void viewUsers()
    {
        // Retrieve the registered users from Firebase
        databaseReference.get()
                .addOnCompleteListener(task ->
                {
                    if (task.isSuccessful())
                    {
                        StringBuilder users = new StringBuilder();

                        for (DataSnapshot snapshot :
                                task.getResult().getChildren())
                        {
                            String username = snapshot.child("username")
                                    .getValue(String.class);

                            String email = snapshot.child("email")
                                    .getValue(String.class);

                            String role = snapshot.child("role")
                                    .getValue(String.class);

                            users.append("Username: ")
                                    .append(username).append("\n");

                            users.append("Email: ")
                                    .append(email).append("\n");

                            users.append("Role: ")
                                    .append(role).append("\n\n");
                        }

                        // Display the users in a dialog
                        new AlertDialog.Builder(AdminActivity.this)
                                .setTitle("Registered Users")
                                .setMessage(users.length() == 0
                                        ? "No registered users"
                                        : users.toString())
                                .setPositiveButton("Close", null)
                                .show();
                    }
                    else
                    {
                        Toast.makeText(this,
                                "Could not load users",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void logout()
    {
        // Sign out and return to the login page
        firebaseAuth.signOut();

        Intent intent = new Intent(
                AdminActivity.this, LoginActivity.class);

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish();
    }
}