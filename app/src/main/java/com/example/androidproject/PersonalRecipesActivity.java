package com.example.androidproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

import model.Recipe;
import model.RecipeAdapter;

public class PersonalRecipesActivity extends AppCompatActivity implements AdapterView.OnItemClickListener,
        View.OnClickListener, ValueEventListener {
    ListView lvRecipes;
    TextView tvTotal;
    Button btnReturn;
    ArrayList<Recipe> personalList = new ArrayList<Recipe>();
    RecipeAdapter recipeAdapter;
    ActivityResultLauncher<Intent> actResLauncher;
    DatabaseReference recipeDatabase;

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
        recipeDatabase = FirebaseDatabase.getInstance(
                        "https://recipecommunityapp-default-rtdb.firebaseio.com")
                .getReference("recipes");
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
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            tvTotal.setText("Please log in to see your recipes");
            return;
        }
        tvTotal.setText("Loading recipes...");
        recipeDatabase.addListenerForSingleValueEvent(this);
    }

    @Override
    public void onDataChange(@NonNull DataSnapshot snapshot) {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        personalList = new ArrayList<Recipe>();
        for (DataSnapshot recipeSnapshot : snapshot.getChildren()) {
            Recipe recipe = recipeSnapshot.getValue(Recipe.class);
            if (recipe != null && recipe.getName() != null) {
                recipe.setRecipeId(recipeSnapshot.getKey());
                if (uid.equals(recipe.getUserId())) {
                    personalList.add(recipe);
                }
            }
        }
        recipeAdapter = new RecipeAdapter(this, personalList);
        lvRecipes.setAdapter(recipeAdapter);
        tvTotal.setText("Total Recipes: " + personalList.size());
    }

    @Override
    public void onCancelled(@NonNull DatabaseError error) {
        tvTotal.setText("Could not load recipes");
        Toast.makeText(this, error.getMessage(), Toast.LENGTH_LONG).show();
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
