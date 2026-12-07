package com.example.androidproject;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

import model.Favorite;
import model.Recipe;
import model.RecipeAdapter;

public class FavoriteRecipesActivity extends AppCompatActivity implements AdapterView.OnItemClickListener {
    ListView lvFavorites;
    ArrayList<Recipe> userFavorites = new ArrayList<Recipe>();
    RecipeAdapter recipeAdapter;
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
        for (int i = 0; i < favoriteList.size(); i++) {
            Favorite favorite = favoriteList.get(i);
            if (favorite.getUsername().equals(LoginActivity.loggedInUser)) {
                userFavorites.add(favorite.getRecipe());
            }
        }
        recipeAdapter = new RecipeAdapter(this, userFavorites);
        lvFavorites.setAdapter(recipeAdapter);
        lvFavorites.setOnItemClickListener(this);
    }

    public static boolean addFavorite(Recipe recipe) {
        for (int i = 0; i < favoriteList.size(); i++) {
            Favorite favorite = favoriteList.get(i);
            if (favorite.getUsername().equals(LoginActivity.loggedInUser)
                    && favorite.getRecipe() == recipe) {
                return false;
            }
        }
        favoriteList.add(new Favorite(LoginActivity.loggedInUser, recipe));
        return true;
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        Toast.makeText(this, userFavorites.get(position).getName(), Toast.LENGTH_SHORT).show();
    }
}