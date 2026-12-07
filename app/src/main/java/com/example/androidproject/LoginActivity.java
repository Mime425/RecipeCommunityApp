
package com.example.androidproject;

import android.os.Bundle;
import android.content.Intent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.android.material.snackbar.Snackbar;

public class LoginActivity extends AppCompatActivity
{
    EditText editEmail;
    EditText editPassword;

    Button btnLogin;
    Button btnRegister;

    FirebaseAuth firebaseAuth;
    public static String loggedInUser = "";

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // CONNECT TO FIREBASE
        firebaseAuth = FirebaseAuth.getInstance();
        // CHECK IF USER IS ALREADY LOGGED IN
        if (firebaseAuth.getCurrentUser() != null) {

            Intent intent = new Intent(LoginActivity.this, MainActivity.class);

            startActivity(intent);
            finish();

            return;
        }

        // CONNECT INPUT FIELDS
        editEmail = findViewById(R.id.editEmail);
        editPassword = findViewById(R.id.editPassword);

        // CONNECT BUTTONS
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);

        // LOGIN BUTTON
        btnLogin.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                String email = editEmail.getText().toString().trim();
                String password = editPassword.getText().toString();

                if (email.isEmpty() || password.isEmpty())
                {
                    Snackbar.make(v, "Please fill in all fields",
                            Snackbar.LENGTH_SHORT).show();
                }
                else
                {
                    firebaseAuth.signInWithEmailAndPassword(email, password)
                            .addOnCompleteListener(task ->
                            {
                                if (task.isSuccessful())
                                {
                                    Intent intent = new Intent(
                                            LoginActivity.this,
                                            MainActivity.class);

                                    startActivity(intent);
                                    finish();
                                }
                                else
                                {
                                    Snackbar.make(v, "Login failed. Check your email and password.",
                                            Snackbar.LENGTH_LONG).show();
                                }
                            });
                }
            }
        });

        // REGISTER BUTTON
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
}
