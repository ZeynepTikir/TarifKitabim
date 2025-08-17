package com.example.tarifkitabim.activities;

import android.os.Bundle;
import android.text.Html;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ImageView;
import android.widget.Toast;


import androidx.appcompat.app.AppCompatActivity;

import com.example.tarifkitabim.R;
import com.example.tarifkitabim.models.Recipe;
import com.example.tarifkitabim.database.RecipeDatabase;

import java.util.Arrays;
import java.util.concurrent.Executors;

public class RecipeDetailActivity extends AppCompatActivity {

    private TextView tvDetailName, tvDetailCategory, tvDetailDescription, tvDetailSteps, tvServings, tvDuration;
    private ImageView ivFavoriteDetail;
    private Recipe currentRecipe;

    private LinearLayout ingredientsContainer;
    private RecipeDatabase db;
    private int recipeId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_detail);

        tvDetailName = findViewById(R.id.tvDetailName);
        tvDetailCategory = findViewById(R.id.tvDetailCategory);
        tvDetailDescription = findViewById(R.id.tvDetailDescription);
        tvDetailSteps = findViewById(R.id.tvDetailSteps);
        ingredientsContainer = findViewById(R.id.ingredientsContainer);
        ivFavoriteDetail = findViewById(R.id.ivFavoriteDetail);
        tvServings = findViewById(R.id.tvServings);
        tvDuration = findViewById(R.id.tvDuration);

        db = RecipeDatabase.getInstance(this);

        // İki farklı key'i de kontrol et
        recipeId = getIntent().getIntExtra("recipe_id", -1);
        if (recipeId == -1) {
            recipeId = getIntent().getIntExtra("recipeId", -1);
        }

        if (recipeId != -1) {
            loadRecipe();
        } else {
            tvDetailName.setText("Tarif bulunamadı");
        }
    }

    private void loadRecipe() {
        Executors.newSingleThreadExecutor().execute(() -> {
            Recipe recipe = db.recipeDao().getRecipeById(recipeId);
            if (recipe != null) {
                currentRecipe = recipe;
                runOnUiThread(() -> showRecipeDetails(recipe));

            }
        });
    }

    private void showRecipeDetails(Recipe recipe) {
        tvDetailName.setText(recipe.getName());
        tvDetailCategory.setText(recipe.getCategory());
        tvDetailDescription.setText(recipe.getDescription());
        tvServings.setText("Kaç kişilik: " + recipe.getServings());
        tvDuration.setText("Süre: " + recipe.getDuration() + " dk");

        // Yapılış adımlarını numaralandır ve numarayı bold yap
        String[] stepsArray = recipe.getSteps().split("\n");
        StringBuilder numberedSteps = new StringBuilder();
        for (int i = 0; i < stepsArray.length; i++) {
            String step = stepsArray[i].trim();
            // Her adımı numaralandırıp altına boşluk bırak
            numberedSteps.append("<b>").append(i + 1).append(".").append("</b> ")
                    .append(step).append("<br><br>");
        }
        // HTML ile bold ve satır boşluğu uygula
        tvDetailSteps.setText(Html.fromHtml(numberedSteps.toString(), Html.FROM_HTML_MODE_LEGACY));

        // Malzemeler checkbox
        String[] ingredientList = recipe.getIngredients().split("\n");
        ingredientsContainer.removeAllViews();
        for (String ing : ingredientList) {
            CheckBox checkBox = new CheckBox(this);
            checkBox.setText(ing.trim());

            // button_color
            checkBox.setButtonTintList(getResources().getColorStateList(R.color.button_color));

            ingredientsContainer.addView(checkBox);
        }

        // Favori butonu görünümü güncelle
        updateFavoriteIcon(recipe.isFavorite());

        // Favori butonuna tıklama
        ivFavoriteDetail.setOnClickListener(v -> {
            boolean newFavorite = !recipe.isFavorite();
            recipe.setFavorite(newFavorite);

            Executors.newSingleThreadExecutor().execute(() -> {
                db.recipeDao().updateRecipe(recipe);
                runOnUiThread(() -> {
                    updateFavoriteIcon(newFavorite);
                    Toast.makeText(this,
                            newFavorite ? "Favorilere eklendi" : "Favorilerden çıkarıldı",
                            Toast.LENGTH_SHORT).show();
                });
            });
        });

    }

    private void updateFavoriteIcon(boolean isFavorite) {
        if (isFavorite) {
            ivFavoriteDetail.setImageResource(R.drawable.ic_favorite);
        } else {
            ivFavoriteDetail.setImageResource(R.drawable.ic_favorite_border);
        }
    }


}
