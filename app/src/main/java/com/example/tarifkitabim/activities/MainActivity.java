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

import java.util.List;

public class MainActivity extends AppCompatActivity implements RecipeAdapter.OnItemClickListener {

    private RecyclerView recyclerView;
    private RecipeAdapter adapter;
    private TextView tvEmpty;

    private boolean showOnlyFavorites = false;
    private ImageView ivFavoritesIcon;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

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
            if (showOnlyFavorites) {
                recipeList = RecipeDatabase.getInstance(this)
                        .recipeDao()
                        .getFavoriteRecipes(); // DAO’da favorileri döndüren sorgu lazım
            } else {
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
