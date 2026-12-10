package model;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.example.androidproject.R;

import java.util.ArrayList;

// adapter = the bridge between our list of recipes and the ListView
// like we covered in class in week 11 (ManipulateCompositeListView_Week11Nov18)
public class RecipeAdapter extends BaseAdapter {
    Context context;
    ArrayList<Recipe> recipeList;

    public RecipeAdapter(Context context, ArrayList<Recipe> recipeList) {
        this.context = context;
        this.recipeList = recipeList;
    }

    // how many rows the list has
    @Override
    public int getCount() {
        return recipeList.size();
    }

    @Override
    public Object getItem(int i) {
        return recipeList.get(i);
    }

    @Override
    public long getItemId(int i) {
        return i;
    }

    // builds one row with our own layout and puts the recipe info in it
    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        if (view == null) {
            view = LayoutInflater.from(context).inflate(R.layout.recipe_one_item, viewGroup, false);
        }
        TextView tvRecipeName = view.findViewById(R.id.tvRecipeName);
        TextView tvCategory = view.findViewById(R.id.tvCategory);
        TextView tvDiet = view.findViewById(R.id.tvDiet);

        Recipe recipe = recipeList.get(i);
        String diet = "";
        if (recipe.isVegan())
            diet = diet + "Vegan ";
        if (recipe.isGlutenFree())
            diet = diet + "Gluten-Free";
        tvRecipeName.setText(recipe.getName());
        tvCategory.setText(recipe.getCategory());
        tvDiet.setText(diet);
        return view;
    }
}