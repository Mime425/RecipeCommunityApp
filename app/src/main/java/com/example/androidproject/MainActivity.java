
package com.example.androidproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    Button btnAddRecipe;
    Button btnViewRecipes;
    Button btnLogout;
    Button btnMyRecipes;
    Button btnFavorites;

    FirebaseAuth firebaseAuth;

    // Load the main menu screen
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Connect to Firebase authentification
        firebaseAuth = FirebaseAuth.getInstance();

        // Check if the user is logged in
        if (firebaseAuth.getCurrentUser() == null) {
            returnToLogin();
            return;
        }

        // Get the email of the logged in user
        LoginActivity.loggedInUser = firebaseAuth.getCurrentUser().getEmail();

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initialize();
    }

    // Connect variables to the xml
    private void initialize() {

        btnAddRecipe = findViewById(R.id.btn_add_recipe);
        btnViewRecipes = findViewById(R.id.btn_view_recipes);
        btnLogout = findViewById(R.id.btnLogout);
        btnMyRecipes = findViewById(R.id.btn_my_recipes);
        btnFavorites = findViewById(R.id.btn_favorites);

        // Set the btn click listeners
        btnAddRecipe.setOnClickListener(this);
        btnViewRecipes.setOnClickListener(this);
        btnLogout.setOnClickListener(this);
        btnMyRecipes.setOnClickListener(this);
        btnFavorites.setOnClickListener(this);
    }

    // Open the selected screen depending on the btn clicked
    @Override
    public void onClick(View view) {

        int id = view.getId();

        if (id == R.id.btn_add_recipe) {
            Intent intent = new Intent(this, AddRecipeActivity.class);
            startActivity(intent);
        }

        if (id == R.id.btn_view_recipes) {
            Intent intent = new Intent(this, RecipeListActivity.class);
            startActivity(intent);
        }

        if (id == R.id.btn_my_recipes) {
            Intent intent = new Intent(this, PersonalRecipesActivity.class);
            startActivity(intent);
        }

        if (id == R.id.btn_favorites) {
            Intent intent = new Intent(this, FavoriteRecipesActivity.class);
            startActivity(intent);
        }

        // Log out the user and return to login
        if (id == R.id.btnLogout) {
            firebaseAuth.signOut();
            LoginActivity.loggedInUser = "";
            returnToLogin();
        }
    }

    // Return to the login screen
    private void returnToLogin() {

        Intent intent = new Intent(this, LoginActivity.class);

        // Clear previous screens so the user cannot go back after logout
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish();
    }
}
