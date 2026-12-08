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

import model.Recipe;
import model.RecipeAdapter;

public class PersonalRecipesActivity extends AppCompatActivity implements AdapterView.OnItemClickListener, View.OnClickListener {
    ListView lvRecipes;
    TextView tvTotal;
    Button btnReturn;
    ArrayList<Recipe> personalList = new ArrayList<Recipe>();
    RecipeAdapter recipeAdapter;
    ActivityResultLauncher<Intent> actResLauncher;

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
        tvTotal = findViewById(R.id.tvTotal);
        btnReturn = findViewById(R.id.btnReturn);
        btnReturn.setOnClickListener(this);
        lvRecipes.setOnItemClickListener(this);
        actResLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult o) {
                        if (o.getResultCode() == RESULT_OK) {
                            loadRecipes();
                        }
                    }
                });
        loadRecipes();
    }

    private void loadRecipes() {
        personalList = new ArrayList<Recipe>();
        for (int i = 0; i < AddRecipeActivity.recipeList.size(); i++) {
            Recipe recipe = AddRecipeActivity.recipeList.get(i);
            if (recipe.getUsername() != null
                    && recipe.getUsername().equals(LoginActivity.loggedInUser)) {
                personalList.add(recipe);
            }
        }
        recipeAdapter = new RecipeAdapter(this, personalList);
        lvRecipes.setAdapter(recipeAdapter);
        tvTotal.setText("Total Recipes: " + personalList.size());
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        RecipeListActivity.selectedRecipe = personalList.get(position);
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
