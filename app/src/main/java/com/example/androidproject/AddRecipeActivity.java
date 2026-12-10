package com.example.androidproject;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import java.util.ArrayList;
import model.Recipe;
import android.content.Intent;

public class AddRecipeActivity extends AppCompatActivity implements View.OnClickListener {
    EditText edName, edIngredients, edInstructions;
    RadioGroup rgCategory;
    RadioButton rbBreakfast, rbLunch, rbDinner;
    CheckBox cbVegan, cbGlutenFree;
    Button btnSave, btnShow, btnReturn;
    TextView tvTitle;
    Recipe editRecipe;
    DatabaseReference recipeDatabase;
    public static ArrayList<Recipe> recipeList = new ArrayList<Recipe>();

    // Load the add recipe screen
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_recipe);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        initialize();
    }

    // Connect variables to the xml
    private void initialize() {
        edName = findViewById(R.id.ed_name);
        edIngredients = findViewById(R.id.ed_ingredients);
        edInstructions = findViewById(R.id.ed_instructions);
        rgCategory = findViewById(R.id.rg_category);
        rbBreakfast = findViewById(R.id.rb_breakfast);
        rbLunch = findViewById(R.id.rb_lunch);
        rbDinner = findViewById(R.id.rb_dinner);
        cbVegan = findViewById(R.id.cb_vegan);
        cbGlutenFree = findViewById(R.id.cb_gluten_free);
        btnSave = findViewById(R.id.btn_save);
        btnShow = findViewById(R.id.btn_show);
        // Set the btn click listeners
        btnSave.setOnClickListener(this);
        btnShow.setOnClickListener(this);
        btnReturn = findViewById(R.id.btn_return);
        btnReturn.setOnClickListener(this);
        tvTitle = findViewById(R.id.tv_title);
        connectDatabase();

        // Check if we are editing existing recipe
        String mode = getIntent().getStringExtra("mode");
        if (mode != null && mode.equals("edit")) {
            editRecipe = RecipeListActivity.selectedRecipe;
            fillWidgets();
        }
    }

    // Fill the fields with the selected recipe
    private void fillWidgets() {
        tvTitle.setText(R.string.edit_recipe);
        btnSave.setText(R.string.save_changes);
        edName.setText(editRecipe.getName());
        edIngredients.setText(editRecipe.getIngredients());
        edInstructions.setText(editRecipe.getInstructions());
        if (editRecipe.getCategory().equals("Breakfast"))
            rbBreakfast.setChecked(true);
        if (editRecipe.getCategory().equals("Lunch"))
            rbLunch.setChecked(true);
        if (editRecipe.getCategory().equals("Dinner"))
            rbDinner.setChecked(true);
        cbVegan.setChecked(editRecipe.isVegan());
        cbGlutenFree.setChecked(editRecipe.isGlutenFree());
    }

    // Connect to the Firebase db
    private void connectDatabase() {
        recipeDatabase = FirebaseDatabase.getInstance(
                        "https://recipecommunityapp-default-rtdb.firebaseio.com")
                .getReference("recipes");
    }

    // For save, return and show recipes btns
    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.btn_save) {
            saveRecipe(view);
        }
        if (id == R.id.btn_return) {
            finish();
        }
        if (id == R.id.btn_show) {
            showAllRecipes();
        }
    }

    private void saveRecipe(View view) {
        try {
            // Get the recipe information entered by the user
            String name = edName.getText().toString();
            String ingredients = edIngredients.getText().toString();
            String instructions = edInstructions.getText().toString();
            String category = "";
            // Get the selected meal category
            int rbChecked = rgCategory.getCheckedRadioButtonId();
            if (rbChecked == R.id.rb_breakfast)
                category = "Breakfast";
            if (rbChecked == R.id.rb_lunch)
                category = "Lunch";
            if (rbChecked == R.id.rb_dinner)
                category = "Dinner";

            // Get the diet options
            boolean vegan = cbVegan.isChecked();
            boolean glutenFree = cbGlutenFree.isChecked();
            // Check if the required fields are filled
            if (name.trim().isEmpty() || ingredients.trim().isEmpty()
                    || instructions.trim().isEmpty() || category.isEmpty()) {
                Snackbar.make(view, "Please complete all fields",
                        Snackbar.LENGTH_LONG).show();
                return;
            }
            // Update an existing recipe using its id
            if (editRecipe != null) {
                editRecipe.setName(name);
                editRecipe.setIngredients(ingredients);
                editRecipe.setInstructions(instructions);
                editRecipe.setCategory(category);
                editRecipe.setVegan(vegan);
                editRecipe.setGlutenFree(glutenFree);
                recipeDatabase.child(editRecipe.getRecipeId()).setValue(editRecipe)
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                Toast.makeText(this, "Recipe updated", Toast.LENGTH_SHORT).show();
                                setResult(RESULT_OK);
                                finish();
                            }
                            else {
                                Snackbar.make(view, "Could not update recipe: "
                                                + task.getException().getMessage(),
                                        Snackbar.LENGTH_LONG).show();
                            }
                        });
                return;
            }

            // Check that the user is logged in before adding a recipe
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user == null) {
                Snackbar.make(view, "Please log in first",
                        Snackbar.LENGTH_LONG).show();
                return;
            }

            // Make a unique id for the new recipe
            String recipeId = recipeDatabase.push().getKey();
            if (recipeId == null) {
                Snackbar.make(view, "Could not create a recipe ID",
                        Snackbar.LENGTH_LONG).show();
                return;
            }

            // Create the recipe and store owner info
            Recipe recipe = new Recipe(name, ingredients,
                    instructions, category, vegan, glutenFree);
            recipe.setRecipeId(recipeId);
            recipe.setUserId(user.getUid());
            recipe.setUsername(LoginActivity.loggedInUser);

            // Disable the btns while saving
            btnSave.setEnabled(false);
            btnShow.setEnabled(false);

            // Save the recipe to Firebase
            recipeDatabase.child(recipeId).setValue(recipe)
                    .addOnCompleteListener(task -> {
                        btnSave.setEnabled(true);
                        btnShow.setEnabled(true);

                        if (task.isSuccessful()) {
                            recipeList.add(recipe);
                            Snackbar.make(view, "Recipe added successfully!",
                                    Snackbar.LENGTH_LONG).show();
                            clearWidgets();
                        }
                        else {
                            Snackbar.make(view, "Could not save recipe: "
                                            + task.getException().getMessage(),
                                    Snackbar.LENGTH_LONG).show();
                        }
                    });

        } catch (Exception e) {
            btnSave.setEnabled(true);
            btnShow.setEnabled(true);
            Snackbar.make(view, e.getMessage(),
                    Snackbar.LENGTH_LONG).show();
        }
    }

    private void showAllRecipes() {

        Intent intent = new Intent(this, RecipeListActivity.class);
        startActivity(intent);
    }

    // Clear the fields/reset the options
    private void clearWidgets() {
        edName.setText(null);
        edIngredients.setText(null);
        edInstructions.setText(null);
        rgCategory.clearCheck();
        cbVegan.setChecked(false);
        cbGlutenFree.setChecked(false);
    }
}