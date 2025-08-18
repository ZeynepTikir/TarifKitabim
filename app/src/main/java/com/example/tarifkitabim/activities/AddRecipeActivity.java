package com.example.tarifkitabim.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tarifkitabim.R;
import com.example.tarifkitabim.models.Recipe;
import com.example.tarifkitabim.database.RecipeDatabase;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class AddRecipeActivity extends AppCompatActivity {

    private TextInputEditText etName, etDescription, etDuration, etServings;
    private AutoCompleteTextView spinnerCategory;
    private MaterialButton btnSaveRecipe, btnAddIngredient, btnAddStep;
    private LinearLayout containerIngredients, containerSteps;

    private RecipeDatabase db;
    private int editRecipeId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_recipe);

        etName = findViewById(R.id.etName);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        etDescription = findViewById(R.id.etDescription);
        etDuration = findViewById(R.id.etDuration);
        etServings = findViewById(R.id.etServings);

        btnSaveRecipe = findViewById(R.id.btnSaveRecipe);
        btnAddIngredient = findViewById(R.id.btnAddIngredient);
        btnAddStep = findViewById(R.id.btnAddStep);

        containerIngredients = findViewById(R.id.containerIngredients);
        containerSteps = findViewById(R.id.containerSteps);

        db = RecipeDatabase.getInstance(this);

        //Kategoriler
        String[] categories = {"Çorba", "Ana Yemek", "Tatlı", "Salata", "Hamur İşi"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, categories);
        spinnerCategory.setAdapter(adapter);

        // İlk satırları ekleyelim
        addNewIngredientField("");
        addNewStepField("");

        // Dinamik ekleme butonları
        btnAddIngredient.setOnClickListener(v -> addNewIngredientField(""));
        btnAddStep.setOnClickListener(v -> addNewStepField(""));

        // Edit mode kontrolü
        editRecipeId = getIntent().getIntExtra("editRecipeId", -1);
        if (editRecipeId != -1) {
            loadRecipeData(editRecipeId);
        }

        btnSaveRecipe.setOnClickListener(v -> saveOrUpdateRecipe());
    }

    private void addNewIngredientField(String text) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        rowParams.setMargins(0, 8, 0, 8);
        row.setLayoutParams(rowParams);

        EditText editText = new EditText(this);
        editText.setHint("Malzeme");
        editText.setText(text);
        editText.setBackgroundResource(R.drawable.edittext_bg);
        editText.setPadding(28, 18, 18, 18);
        LinearLayout.LayoutParams etParams = new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
        );
        editText.setLayoutParams(etParams);

        // Çöp kutusu ikonlu ImageButton
        ImageButton btnDelete = new ImageButton(this);
        btnDelete.setImageResource(R.drawable.ic_delete); // Drawable içinde çöp kutusu ikonu
        btnDelete.setBackgroundColor(android.graphics.Color.TRANSPARENT); // buton arka planı yok
        btnDelete.setPadding(8, 8, 8, 8);
        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        btnParams.setMargins(8, 0, 0, 0);
        btnDelete.setLayoutParams(btnParams);

        btnDelete.setOnClickListener(v -> containerIngredients.removeView(row));

        row.addView(editText);
        row.addView(btnDelete);

        containerIngredients.addView(row);
    }

    private void addNewStepField(String text) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        rowParams.setMargins(0, 8, 0, 8);
        row.setLayoutParams(rowParams);

        EditText editText = new EditText(this);
        editText.setHint("Adım");
        editText.setText(text);
        editText.setBackgroundResource(R.drawable.edittext_bg);
        editText.setPadding(28, 18, 18, 18);
        LinearLayout.LayoutParams etParams = new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
        );
        editText.setLayoutParams(etParams);

        ImageButton btnDelete = new ImageButton(this);
        btnDelete.setImageResource(R.drawable.ic_delete);
        btnDelete.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        btnDelete.setPadding(8, 8, 8, 8);
        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        btnParams.setMargins(8, 0, 0, 0);
        btnDelete.setLayoutParams(btnParams);

        btnDelete.setOnClickListener(v -> containerSteps.removeView(row));

        row.addView(editText);
        row.addView(btnDelete);

        containerSteps.addView(row);
    }



    private void loadRecipeData(int recipeId) {
        Executors.newSingleThreadExecutor().execute(() -> {
            Recipe recipe = db.recipeDao().getRecipeById(recipeId);
            if (recipe != null) {
                runOnUiThread(() -> {
                    etName.setText(recipe.getName());
                    spinnerCategory.setText(recipe.getCategory(), false);
                    etDescription.setText(recipe.getDescription());
                    etDuration.setText(String.valueOf(recipe.getDuration()));
                    etServings.setText(String.valueOf(recipe.getServings()));


                    containerIngredients.removeAllViews();
                    containerSteps.removeAllViews();

                    String[] ingredientsArray = recipe.getIngredients().split("\n");
                    for (String ing : ingredientsArray) {
                        addNewIngredientField(ing.trim());
                    }

                    String[] stepsArray = recipe.getSteps().split("\n");
                    for (String step : stepsArray) {
                        addNewStepField(step.trim());
                    }
                });
            }
        });
    }

    private void saveOrUpdateRecipe() {
        String name = etName.getText().toString().trim();
        String category = spinnerCategory.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String durationStr = etDuration.getText().toString().trim();
        String servingsStr = etServings.getText().toString().trim();


        String ingredients = joinEditTextValues(containerIngredients);
        String steps = joinEditTextValues(containerSteps);

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(category) ||
                TextUtils.isEmpty(ingredients) || TextUtils.isEmpty(steps) ||
                TextUtils.isEmpty(durationStr) || TextUtils.isEmpty(servingsStr)) {
            Toast.makeText(this, "Lütfen tüm alanları doldurun", Toast.LENGTH_SHORT).show();
            return;
        }

        int duration, servings;
        try {
            duration = Integer.parseInt(durationStr);
            servings = Integer.parseInt(servingsStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Süre ve Kişi Sayısı sayı olmalı", Toast.LENGTH_SHORT).show();
            return;
        }

        Recipe recipe = new Recipe();
        recipe.setName(name);
        recipe.setCategory(category);
        recipe.setDescription(description);
        recipe.setIngredients(ingredients);
        recipe.setSteps(steps);
        recipe.setDuration(duration);
        recipe.setServings(servings);
        recipe.setFavorite(false);

        Executors.newSingleThreadExecutor().execute(() -> {
            if (editRecipeId == -1) {
                db.recipeDao().insertRecipe(recipe);
            } else {
                recipe.setId(editRecipeId);
                db.recipeDao().updateRecipe(recipe);
            }

            runOnUiThread(() -> {
                Toast.makeText(this,
                        editRecipeId == -1 ? "Tarif kaydedildi" : "Tarif güncellendi",
                        Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }

    private String joinEditTextValues(LinearLayout container) {
        List<String> values = new ArrayList<>();
        for (int i = 0; i < container.getChildCount(); i++) {
            LinearLayout row = (LinearLayout) container.getChildAt(i);
            EditText et = (EditText) row.getChildAt(0);
            String text = et.getText().toString().trim();
            if (!TextUtils.isEmpty(text)) {
                values.add(text);
            }
        }
        return TextUtils.join("\n", values);
    }
}
