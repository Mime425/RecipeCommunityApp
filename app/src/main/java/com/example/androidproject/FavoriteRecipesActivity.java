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
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

import model.Recipe;
import model.RecipeAdapter;

public class FavoriteRecipesActivity extends AppCompatActivity
        implements AdapterView.OnItemClickListener, View.OnClickListener,
        ValueEventListener, ChildEventListener {
    ListView lvFavorites;
    TextView tvTotal;
    Button btnReturn;
    ArrayList<Recipe> userFavorites = new ArrayList<Recipe>();
    RecipeAdapter recipeAdapter;
    DatabaseReference recipeDatabase;
    DatabaseReference favoriteDatabase;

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
        showFavorites();
        recipeDatabase = FirebaseDatabase.getInstance().getReference("recipes");
        favoriteDatabase = FirebaseDatabase.getInstance().getReference("favorites")
                .child(FirebaseAuth.getInstance().getCurrentUser().getUid());
        favoriteDatabase.addChildEventListener(this);
    }

    private void showFavorites() {
        recipeAdapter = new RecipeAdapter(this, userFavorites);
        lvFavorites.setAdapter(recipeAdapter);
        tvTotal.setText("Total Recipes: " + userFavorites.size());
    }

    @Override
    public void onChildAdded(@NonNull DataSnapshot snapshot,
            @Nullable String previousChildName) {
        String recipeId = snapshot.getValue().toString();
        recipeDatabase.child(recipeId).addListenerForSingleValueEvent(this);
    }

    @Override
    public void onDataChange(@NonNull DataSnapshot snapshot) {
        if (snapshot.exists()) {
            Recipe recipe = snapshot.getValue(Recipe.class);
            userFavorites.add(recipe);
            showFavorites();
        }
    }

    @Override
    public void onChildChanged(@NonNull DataSnapshot snapshot,
            @Nullable String previousChildName) {
    }

    @Override
    public void onChildRemoved(@NonNull DataSnapshot snapshot) {
        String recipeId = snapshot.getValue().toString();
        for (int i = 0; i < userFavorites.size(); i++) {
            if (userFavorites.get(i).getRecipeId().equals(recipeId)) {
                userFavorites.remove(i);
                showFavorites();
                return;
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
        RecipeListActivity.selectedRecipe = userFavorites.get(position);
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
