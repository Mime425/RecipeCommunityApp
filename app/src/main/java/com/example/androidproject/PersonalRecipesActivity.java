package com.example.androidproject;

import android.os.Bundle;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import android.view.View;
import android.widget.AdapterView;

import model.Recipe;
import model.RecipeAdapter;

public class PersonalRecipesActivity extends AppCompatActivity implements AdapterView.OnItemClickListener {
    ListView lvRecipes;
    ArrayList<Recipe> personalList = new ArrayList<Recipe>();
    RecipeAdapter recipeAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_personal_recipes);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        initialize();
    }

    private void initialize() {
        lvRecipes = findViewById(R.id.lvRecipes);
        for (int i = 0; i < AddRecipeActivity.recipeList.size(); i++) {
            Recipe recipe = AddRecipeActivity.recipeList.get(i);
            if (recipe.getUsername() != null
                    && recipe.getUsername().equals(LoginActivity.loggedInUser)) {
                personalList.add(recipe);
            }
        }
        recipeAdapter = new RecipeAdapter(this, personalList);
        lvRecipes.setAdapter(recipeAdapter);
        lvRecipes.setOnItemClickListener(this);

    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        Toast.makeText(this, personalList.get(position).getName(), Toast.LENGTH_SHORT).show();
    }
}