package com.example.tarifkitabim.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tarifkitabim.R;
import com.example.tarifkitabim.adapters.RecipeAdapter;
import com.example.tarifkitabim.database.RecipeDatabase;
import com.example.tarifkitabim.models.Recipe;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements RecipeAdapter.OnItemClickListener {

    private RecyclerView recyclerView;
    private RecipeAdapter adapter;
    private TextView tvEmpty;

    private boolean showOnlyFavorites = false;
    private ImageView ivFavoritesIcon;

    private LinearLayout categoryContainer;
    private String selectedCategory = null; // aktif kategori

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        categoryContainer = findViewById(R.id.categoryContainer);

        // Kategoriler
        String[] categories = {"Çorba", "Ana Yemek", "Tatlı", "Salata", "Hamur İşi"};

        // Dinamik buton ekleme
        for (String cat : categories) {
            TextView tv = new TextView(this);
            tv.setText(cat);
            tv.setPadding(32, 16, 32, 16);
            tv.setBackgroundResource(R.drawable.bg_category); // selector arkaplan
            tv.setTextColor(getResources().getColorStateList(R.color.category_text_selector));
            tv.setTextSize(16);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(8, 0, 8, 0);
            tv.setLayoutParams(params);

            tv.setOnClickListener(v -> {
                if (selectedCategory != null && selectedCategory.equals(cat)) {
                    // aynı kategoriye tekrar tıklandı -> kaldır
                    selectedCategory = null;
                    tv.setSelected(false);
                } else {
                    selectedCategory = cat;
                    // tüm butonları resetle
                    for (int i = 0; i < categoryContainer.getChildCount(); i++) {
                        categoryContainer.getChildAt(i).setSelected(false);
                    }
                    tv.setSelected(true);
                }
                loadRecipes();
            });

            categoryContainer.addView(tv);
        }

        recyclerView = findViewById(R.id.recyclerView);
        tvEmpty = findViewById(R.id.tvEmpty);
        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        fabAdd.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AddRecipeActivity.class))
        );

        LinearLayout btnFavorites = findViewById(R.id.btnFavorites);
        ivFavoritesIcon = btnFavorites.findViewById(R.id.ivFavoriteIcon); // xml’deki ImageView

        btnFavorites.setOnClickListener(v -> {
            showOnlyFavorites = !showOnlyFavorites; // toggle
            ivFavoritesIcon.setImageResource(showOnlyFavorites ?
                    R.drawable.ic_favorite : R.drawable.ic_favorite_border);
            loadRecipes(); // listeyi yenile
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRecipes();
    }

    private void loadRecipes() {
        new Thread(() -> {
            List<Recipe> recipeList;

            if (selectedCategory != null && showOnlyFavorites) {
                // Hem kategori hem favori filtresi aktif
                List<Recipe> categoryList = RecipeDatabase.getInstance(this)
                        .recipeDao()
                        .getRecipesByCategory(selectedCategory);

                recipeList = new ArrayList<>();
                for (Recipe r : categoryList) {
                    if (r.isFavorite()) {
                        recipeList.add(r);
                    }
                }

            } else if (selectedCategory != null) {
                // Sadece kategori filtresi
                recipeList = RecipeDatabase.getInstance(this)
                        .recipeDao()
                        .getRecipesByCategory(selectedCategory);
            } else if (showOnlyFavorites) {
                // Sadece favori filtresi
                recipeList = RecipeDatabase.getInstance(this)
                        .recipeDao()
                        .getFavoriteRecipes();
            } else {
                // Hiç filtre yok
                recipeList = RecipeDatabase.getInstance(this)
                        .recipeDao()
                        .getAllRecipes();
            }

            runOnUiThread(() -> {
                if (recipeList.isEmpty()) {
                    tvEmpty.setVisibility(TextView.VISIBLE);
                    recyclerView.setVisibility(RecyclerView.GONE);
                } else {
                    tvEmpty.setVisibility(TextView.GONE);
                    recyclerView.setVisibility(RecyclerView.VISIBLE);
                    adapter = new RecipeAdapter(this, recipeList, this);
                    recyclerView.setAdapter(adapter);
                }
            });
        }).start();
    }



    @Override
    public void onItemClick(Recipe recipe) {
        Intent intent = new Intent(MainActivity.this, RecipeDetailActivity.class);
        intent.putExtra("recipeId", recipe.getId());
        startActivity(intent);
    }

    @Override
    public void onItemDelete(Recipe recipe) {
        new AlertDialog.Builder(this)
                .setTitle("Tarifi Sil")
                .setMessage(recipe.getName() + " tarifini silmek istediğinize emin misiniz?")
                .setPositiveButton("Evet", (dialog, which) -> {
                    new Thread(() -> {
                        RecipeDatabase.getInstance(this)
                                .recipeDao()
                                .deleteRecipeById(recipe.getId());
                        runOnUiThread(this::loadRecipes);
                    }).start();
                })
                .setNegativeButton("Hayır", null)
                .show();
    }

    @Override
    public void onItemEdit(Recipe recipe) {
        Intent intent = new Intent(MainActivity.this, AddRecipeActivity.class);
        intent.putExtra("editRecipeId", recipe.getId());
        startActivity(intent);
    }

    @Override
    public void onItemFavoriteToggle(Recipe recipe, boolean isFavorite) {
        // Favori durumunu Room veritabanında güncelle
        recipe.setFavorite(isFavorite);
        new Thread(() -> {
            RecipeDatabase.getInstance(this).recipeDao().updateRecipe(recipe);
            runOnUiThread(this::loadRecipes); // UI’yı yenile
        }).start();
    }
}
