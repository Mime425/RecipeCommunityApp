package com.example.androidproject;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import java.util.ArrayList;
import model.Recipe;
import android.widget.AdapterView;
import android.widget.Toast;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ChildEventListener;



public class RecipeListActivity extends AppCompatActivity implements View.OnClickListener,
        AdapterView.OnItemClickListener, ChildEventListener {

    ListView lvRecipes;
    TextView tvTotal;
    Button btnReturn, btnSearch, btnReset;
    EditText edSearch;
    Spinner spCategory;
    CheckBox cbVegan, cbGlutenFree;
    ArrayList<Recipe> recipeList;
    ArrayList<Recipe> filteredList;
    ArrayList<String> categoryList;
    ArrayAdapter<String> categoryAdapter;
    ArrayAdapter<Recipe> recipeAdapter;
    public static Recipe selectedRecipe;
    DatabaseReference recipeDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_recipe_list);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initialize();
    }
    private void initialize() {
        lvRecipes = findViewById(R.id.lv_recipes);
        tvTotal = findViewById(R.id.tv_total);
        btnReturn = findViewById(R.id.btn_return);
        edSearch = findViewById(R.id.ed_search);
        spCategory = findViewById(R.id.sp_category);
        cbVegan = findViewById(R.id.cb_vegan);
        cbGlutenFree = findViewById(R.id.cb_gluten_free);
        btnSearch = findViewById(R.id.btn_search);
        btnReset = findViewById(R.id.btn_reset);

        btnReturn.setOnClickListener(this);
        btnSearch.setOnClickListener(this);
        btnReset.setOnClickListener(this);

        categoryList = new ArrayList<String>();
        categoryList.add("All Categories");
        categoryList.add("Breakfast");
        categoryList.add("Lunch");
        categoryList.add("Dinner");

        categoryAdapter = new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_item, categoryList);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(categoryAdapter);

        recipeList = AddRecipeActivity.recipeList;
        lvRecipes.setOnItemClickListener(this);

        recipeDatabase = FirebaseDatabase.getInstance(
                        "https://recipecommunityapp-default-rtdb.firebaseio.com")
                .getReference("recipes");
    }

    @Override
    protected void onResume() {
        super.onResume();
        findAllRecipes();
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Remove the listener when leaving this screen.
        recipeDatabase.removeEventListener(this);
    }

    private void findAllRecipes() {
        recipeList.clear();
        searchRecipes();

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            tvTotal.setText("Please log in to view recipes");
            Toast.makeText(this, "Please log in first", Toast.LENGTH_LONG).show();
            return;
        }

        // Same way as Find All in Week 6.
        recipeDatabase.addChildEventListener(this);
    }

    @Override
    public void onChildAdded(@NonNull DataSnapshot snapshot,
                             @Nullable String previousChildName) {
        Recipe recipe = snapshot.getValue(Recipe.class);

        if (recipe != null && recipe.getName() != null) {
            recipe.setRecipeId(snapshot.getKey());

            int position = findRecipe(recipe.getRecipeId());
            if (position == -1) {
                recipeList.add(recipe);
            }
            else {
                recipeList.set(position, recipe);
            }
            searchRecipes();
        }
    }

    @Override
    public void onChildChanged(@NonNull DataSnapshot snapshot,
                               @Nullable String previousChildName) {
        // Replace the existing recipe instead of adding a duplicate.
        Recipe recipe = snapshot.getValue(Recipe.class);
        int position = findRecipe(snapshot.getKey());

        if (recipe != null && recipe.getName() != null) {
            recipe.setRecipeId(snapshot.getKey());
            if (position != -1) {
                recipeList.set(position, recipe);
            }
            else {
                recipeList.add(recipe);
            }
        }
        else if (position != -1) {
            recipeList.remove(position);
        }
        searchRecipes();
    }

    @Override
    public void onChildRemoved(@NonNull DataSnapshot snapshot) {
        int position = findRecipe(snapshot.getKey());

        if (position != -1) {
            recipeList.remove(position);
            searchRecipes();
        }
    }

    @Override
    public void onChildMoved(@NonNull DataSnapshot snapshot,
                             @Nullable String previousChildName) {
        // No custom ordering is used.
    }

    @Override
    public void onCancelled(@NonNull DatabaseError error) {
        recipeList.clear();
        searchRecipes();
        tvTotal.setText("Could not load recipes");
        Toast.makeText(this, error.getMessage(), Toast.LENGTH_LONG).show();
    }

    private int findRecipe(String recipeId) {
        for (int i = 0; i < recipeList.size(); i++) {
            if (recipeId != null && recipeId.equals(recipeList.get(i).getRecipeId())) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.btn_return) {
            finish();
        }
        if (id == R.id.btn_search) {
            searchRecipes();
        }
        if (id == R.id.btn_reset) {
            clearWidgets();
            searchRecipes();
        }
    }

    private void searchRecipes() {
        String name = edSearch.getText().toString().trim().toLowerCase();
        String category = spCategory.getSelectedItem().toString();
        boolean vegan = cbVegan.isChecked();
        boolean glutenFree = cbGlutenFree.isChecked();

        filteredList = new ArrayList<Recipe>();

        // Search and filter the recipes without changing the original list
        for (Recipe recipe : recipeList) {
            boolean nameMatch = recipe.getName() != null
                    && recipe.getName().toLowerCase().contains(name);
            boolean categoryMatch = category.equals("All Categories")
                    || category.equals(recipe.getCategory());
            boolean veganMatch = !vegan || recipe.isVegan();
            boolean glutenFreeMatch = !glutenFree || recipe.isGlutenFree();

            if (nameMatch && categoryMatch && veganMatch && glutenFreeMatch) {
                filteredList.add(recipe);
            }
        }

        recipeAdapter = new ArrayAdapter<Recipe>(this,
                R.layout.recipe_item, filteredList);
        lvRecipes.setAdapter(recipeAdapter);
        tvTotal.setText("Total Recipes: " + recipeList.size()
                + " | Showing: " + filteredList.size());
    }

    private void clearWidgets() {
        edSearch.setText(null);
        spCategory.setSelection(0);
        cbVegan.setChecked(false);
        cbGlutenFree.setChecked(false);
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        selectedRecipe = filteredList.get(position);

        Intent intent = new Intent(this, RecipeDetailsActivity.class);
        startActivity(intent);
    }
}