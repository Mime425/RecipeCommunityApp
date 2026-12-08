package com.example.androidproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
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

import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import model.Recipe;

public class RecipeDetailsActivity extends AppCompatActivity implements View.OnClickListener {

    TextView tvName, tvCategory, tvIngredients, tvInstructions;
    TextView tvVegan, tvGlutenFree;

    Button btnReturn;
    Button btnFavorite;
    Button btnEdit;
    Button btnDelete;

    Recipe recipe;
    ActivityResultLauncher<Intent> actResLauncher;
    DatabaseReference recipeDatabase;
    DatabaseReference favoriteReference;
    boolean favorite = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_recipe_details);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        initialize();
    }
    private void initialize() {

        tvName = findViewById(R.id.tv_name);
        tvCategory = findViewById(R.id.tv_category);
        tvIngredients = findViewById(R.id.tv_ingredients);
        tvInstructions = findViewById(R.id.tv_instructions);

        tvVegan = findViewById(R.id.tv_vegan);
        tvGlutenFree = findViewById(R.id.tv_gluten_free);

        btnReturn = findViewById(R.id.btn_return);
        btnFavorite = findViewById(R.id.btn_favorite);
        btnEdit = findViewById(R.id.btn_edit);
        btnDelete = findViewById(R.id.btn_delete);

        btnReturn.setOnClickListener(this);
        btnFavorite.setOnClickListener(this);
        btnEdit.setOnClickListener(this);
        btnDelete.setOnClickListener(this);

        actResLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult o) {
                        if (o.getResultCode() == RESULT_OK) {
                            displayRecipe();
                            setResult(RESULT_OK);
                        }
                    }
                });

        recipeDatabase = FirebaseDatabase.getInstance(
                        "https://recipecommunityapp-default-rtdb.firebaseio.com")
                .getReference("recipes");

        recipe = RecipeListActivity.selectedRecipe;
        displayRecipe();
        checkFavorite();
    }

    private void displayRecipe() {
        if (recipe != null) {

            tvName.setText(recipe.getName());
            tvCategory.setText(recipe.getCategory());
            tvIngredients.setText(recipe.getIngredients());
            tvInstructions.setText(recipe.getInstructions());

            if (recipe.isVegan()) {
                tvVegan.setText("Vegan: Yes");
            }
            else {
                tvVegan.setText("Vegan: No");
            }

            if (recipe.isGlutenFree()) {
                tvGlutenFree.setText("Gluten-Free: Yes");
            }
            else {
                tvGlutenFree.setText("Gluten-Free: No");
            }

        }
    }

    private void checkFavorite() {
        if (recipe == null || recipe.getRecipeId() == null
                || FirebaseAuth.getInstance().getCurrentUser() == null) {
            return;
        }
        favoriteReference = FavoriteRecipesActivity.getFavoritesReference()
                .child(recipe.getRecipeId());
        favoriteReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                favorite = snapshot.exists();
                showFavoriteButton();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }

    private void showFavoriteButton() {
        if (favorite) {
            btnFavorite.setText(R.string.remove_favorite);
        }
        else {
            btnFavorite.setText(R.string.add_favorite);
        }
    }

    private boolean isOwner() {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            return false;
        }
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        return uid.equals(recipe.getUserId());
    }

    @Override
    public void onClick(View view) {

        int id = view.getId();

        if (id == R.id.btn_return) {
            finish();
        }

        if (id == R.id.btn_favorite) {
            if (favoriteReference == null) {
                Snackbar.make(view, "Please log in first", Snackbar.LENGTH_LONG).show();
                return;
            }
            if (favorite) {
                favoriteReference.removeValue();
                favorite = false;
                Snackbar.make(view, "Removed from favorites", Snackbar.LENGTH_LONG).show();
            }
            else {
                favoriteReference.setValue(true);
                favorite = true;
                Snackbar.make(view, "Added to favorites", Snackbar.LENGTH_LONG).show();
            }
            showFavoriteButton();
            setResult(RESULT_OK);
        }

        if (id == R.id.btn_edit) {
            if (!isOwner()) {
                Snackbar.make(view, "You can only edit your own recipes", Snackbar.LENGTH_LONG).show();
                return;
            }
            Intent intent = new Intent(this, AddRecipeActivity.class);
            intent.putExtra("mode", "edit");
            actResLauncher.launch(intent);
        }

        if (id == R.id.btn_delete) {
            if (!isOwner()) {
                Snackbar.make(view, "You can only delete your own recipes", Snackbar.LENGTH_LONG).show();
                return;
            }
            recipeDatabase.child(recipe.getRecipeId()).removeValue()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            if (favoriteReference != null) {
                                favoriteReference.removeValue();
                            }
                            AddRecipeActivity.recipeList.remove(recipe);
                            Toast.makeText(this, "Recipe deleted", Toast.LENGTH_SHORT).show();
                            setResult(RESULT_OK);
                            finish();
                        }
                        else {
                            Snackbar.make(view, "Could not delete recipe: "
                                            + task.getException().getMessage(),
                                    Snackbar.LENGTH_LONG).show();
                        }
                    });
        }
    }
}
