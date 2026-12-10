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
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;

import model.Recipe;
import model.RecipeAdapter;

public class PersonalRecipesActivity extends AppCompatActivity
        implements AdapterView.OnItemClickListener, View.OnClickListener, ChildEventListener {
    ListView lvRecipes;
    TextView tvTotal;
    Button btnReturn;
    ArrayList<Recipe> personalList = new ArrayList<Recipe>();
    RecipeAdapter recipeAdapter;
    DatabaseReference recipeDatabase;
    String uid;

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
        // the uid from Firebase Authentication, it's how we know which recipes are mine
        uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        showRecipes();
        recipeDatabase = FirebaseDatabase.getInstance().getReference("recipes");
        // listen to every recipe, onChildAdded runs once for each one
        // like we covered in class in week 6 (PrjFirebaseWeek6Oct22)
        recipeDatabase.addChildEventListener(this);
    }

    private void showRecipes() {
        recipeAdapter = new RecipeAdapter(this, personalList);
        lvRecipes.setAdapter(recipeAdapter);
        tvTotal.setText("Total Recipes: " + personalList.size());
    }

    // find where a recipe is in my list so i can replace or remove it
    private int findRecipe(String recipeId) {
        for (int i = 0; i < personalList.size(); i++) {
            if (personalList.get(i).getRecipeId().equals(recipeId)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public void onChildAdded(@NonNull DataSnapshot snapshot,
            @Nullable String previousChildName) {
        Recipe recipe = snapshot.getValue(Recipe.class);
        // only keep the recipe if its userId matches my uid
        if (recipe != null && recipe.getRecipeId() != null
                && uid.equals(recipe.getUserId())) {
            personalList.add(recipe);
            showRecipes();
        }
    }

    // a recipe was edited, update it in the list too
    @Override
    public void onChildChanged(@NonNull DataSnapshot snapshot,
            @Nullable String previousChildName) {
        Recipe recipe = snapshot.getValue(Recipe.class);
        if (recipe != null && recipe.getRecipeId() != null) {
            int index = findRecipe(recipe.getRecipeId());
            if (index != -1) {
                personalList.set(index, recipe);
                showRecipes();
            }
        }
    }

    // a recipe was deleted, take it out of the list too
    @Override
    public void onChildRemoved(@NonNull DataSnapshot snapshot) {
        Recipe recipe = snapshot.getValue(Recipe.class);
        if (recipe != null && recipe.getRecipeId() != null) {
            int index = findRecipe(recipe.getRecipeId());
            if (index != -1) {
                personalList.remove(index);
                showRecipes();
            }
        }
    }

    @Override
    public void onChildMoved(@NonNull DataSnapshot snapshot,
            @Nullable String previousChildName) {
    }

    @Override
    public void onCancelled(@NonNull DatabaseError error) {
        Toast.makeText(this, error.getMessage(), Toast.LENGTH_LONG).show();
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        // save the clicked recipe so the details page knows which one to show
        RecipeListActivity.selectedRecipe = personalList.get(position);
        Intent intent = new Intent(this, RecipeDetailsActivity.class);
        startActivity(intent);
    }

    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.btnReturn) {
            finish();
        }
    }
}
