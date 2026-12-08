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

public class FavoriteRecipesActivity extends AppCompatActivity implements AdapterView.OnItemClickListener, View.OnClickListener {
    ListView lvFavorites;
    TextView tvTotal;
    Button btnReturn;
    ArrayList<Recipe> userFavorites = new ArrayList<Recipe>();
    ArrayList<String> favoriteIds = new ArrayList<String>();
    RecipeAdapter recipeAdapter;
    ActivityResultLauncher<Intent> actResLauncher;
    DatabaseReference recipeDatabase;

    public static DatabaseReference getFavoritesReference() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        return FirebaseDatabase.getInstance(
                        "https://recipecommunityapp-default-rtdb.firebaseio.com")
                .getReference("favorites").child(uid);
    }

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
        recipeDatabase = FirebaseDatabase.getInstance(
                        "https://recipecommunityapp-default-rtdb.firebaseio.com")
                .getReference("recipes");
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
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            tvTotal.setText("Please log in to see your favorites");
            return;
        }
        tvTotal.setText("Loading favorites...");
        getFavoritesReference().addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                favoriteIds = new ArrayList<String>();
                for (DataSnapshot favoriteSnapshot : snapshot.getChildren()) {
                    favoriteIds.add(favoriteSnapshot.getKey());
                }
                loadFavoriteRecipes();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                showError(error);
            }
        });
    }

    private void loadFavoriteRecipes() {
        recipeDatabase.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                userFavorites = new ArrayList<Recipe>();
                for (DataSnapshot recipeSnapshot : snapshot.getChildren()) {
                    Recipe recipe = recipeSnapshot.getValue(Recipe.class);
                    if (recipe != null && recipe.getName() != null
                            && favoriteIds.contains(recipeSnapshot.getKey())) {
                        recipe.setRecipeId(recipeSnapshot.getKey());
                        userFavorites.add(recipe);
                    }
                }
                showFavorites();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                showError(error);
            }
        });
    }

    private void showFavorites() {
        recipeAdapter = new RecipeAdapter(this, userFavorites);
        lvFavorites.setAdapter(recipeAdapter);
        tvTotal.setText("Total Recipes: " + userFavorites.size());
    }

    private void showError(DatabaseError error) {
        tvTotal.setText("Could not load favorites");
        Toast.makeText(this, error.getMessage(), Toast.LENGTH_LONG).show();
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
