package com.example.androidproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

import model.Favorite;
import model.Recipe;
import model.RecipeAdapter;

public class FavoriteRecipesActivity extends AppCompatActivity implements AdapterView.OnItemClickListener, View.OnClickListener {
    ListView lvFavorites;
    TextView tvTotal;
    Button btnReturn;
    ArrayList<Recipe> userFavorites = new ArrayList<Recipe>();
    RecipeAdapter recipeAdapter;
    ActivityResultLauncher<Intent> actResLauncher;
    public static ArrayList<Favorite> favoriteList = new ArrayList<Favorite>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_favorite_recipes);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        initialize();
    }

    private void initialize() {
        lvFavorites = findViewById(R.id.lvFavorites);
        tvTotal = findViewById(R.id.tvTotal);
        btnReturn = findViewById(R.id.btnReturn);
        btnReturn.setOnClickListener(this);
        lvFavorites.setOnItemClickListener(this);
        actResLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult o) {
                        if (o.getResultCode() == RESULT_OK) {
                            loadFavorites();
                        }
                    }
                });
        loadFavorites();
    }

    private void loadFavorites() {
        userFavorites = new ArrayList<Recipe>();
        for (int i = 0; i < favoriteList.size(); i++) {
            Favorite favorite = favoriteList.get(i);
            if (favorite.getUsername().equals(LoginActivity.loggedInUser)) {
                userFavorites.add(favorite.getRecipe());
            }
        }
        recipeAdapter = new RecipeAdapter(this, userFavorites);
        lvFavorites.setAdapter(recipeAdapter);
        tvTotal.setText("Total Recipes: " + userFavorites.size());
    }

    public static boolean isFavorite(Recipe recipe) {
        for (int i = 0; i < favoriteList.size(); i++) {
            Favorite favorite = favoriteList.get(i);
            if (favorite.getUsername().equals(LoginActivity.loggedInUser)
                    && favorite.getRecipe() == recipe) {
                return true;
            }
        }
        return false;
    }

    public static boolean addFavorite(Recipe recipe) {
        if (isFavorite(recipe)) {
            return false;
        }
        favoriteList.add(new Favorite(LoginActivity.loggedInUser, recipe));
        return true;
    }

    public static void removeFavorite(Recipe recipe) {
        for (int i = favoriteList.size() - 1; i >= 0; i--) {
            Favorite favorite = favoriteList.get(i);
            if (favorite.getUsername().equals(LoginActivity.loggedInUser)
                    && favorite.getRecipe() == recipe) {
                favoriteList.remove(i);
            }
        }
    }

    public static void removeRecipeFromAllFavorites(Recipe recipe) {
        for (int i = favoriteList.size() - 1; i >= 0; i--) {
            if (favoriteList.get(i).getRecipe() == recipe) {
                favoriteList.remove(i);
            }
        }
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        RecipeListActivity.selectedRecipe = userFavorites.get(position);
        Intent intent = new Intent(this, RecipeDetailsActivity.class);
        actResLauncher.launch(intent);
    }

    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.btnReturn) {
            finish();
        }
    }
}
