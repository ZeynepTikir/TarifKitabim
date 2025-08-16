package com.example.tarifkitabim.adapters;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tarifkitabim.R;
import com.example.tarifkitabim.database.RecipeDatabase;
import com.example.tarifkitabim.models.Recipe;

import java.util.List;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder> {

    private Context context;
    private List<Recipe> recipeList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Recipe recipe);
        void onItemDelete(Recipe recipe);
        void onItemEdit(Recipe recipe);
        void onItemFavoriteToggle(Recipe recipe, boolean isFavorite);
    }

    public RecipeAdapter(Context context, List<Recipe> recipeList, OnItemClickListener listener) {
        this.context = context;
        this.recipeList = recipeList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public RecipeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_recipe, parent, false);
        return new RecipeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecipeViewHolder holder, int position) {
        Recipe recipe = recipeList.get(position);

        holder.name.setText(recipe.getName());
        holder.category.setText(recipe.getCategory());

        // Favori durumu
        holder.ivFavorite.setImageResource(recipe.isFavorite() ?
                R.drawable.ic_favorite : R.drawable.ic_favorite_border);


        // Rengi sabit tut (button_color)
        holder.ivFavorite.setImageTintList(ColorStateList.valueOf(
                ContextCompat.getColor(context, R.color.button_color)
        ));

        holder.ivFavorite.setOnClickListener(v -> {
            boolean newFavorite = !recipe.isFavorite();
            recipe.setFavorite(newFavorite);

            // İkon güncelle
            holder.ivFavorite.setImageResource(newFavorite ?
                    R.drawable.ic_favorite : R.drawable.ic_favorite_border);



            // Veritabanına kaydet
            new Thread(() -> {
                RecipeDatabase.getInstance(context)
                        .recipeDao()
                        .updateRecipe(recipe);
            }).start();

            // Opsiyonel callback
            if (listener != null) {
                listener.onItemFavoriteToggle(recipe, newFavorite);
            }
        });

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(recipe);
        });

        holder.itemView.setOnLongClickListener(v -> {
            new android.app.AlertDialog.Builder(context)
                    .setTitle("İşlem Seçin")
                    .setItems(new String[]{"Düzenle", "Sil"}, (dialog, which) -> {
                        if (which == 0) {
                            listener.onItemEdit(recipe);
                        } else if (which == 1) {
                            listener.onItemDelete(recipe);
                        }
                    })
                    .show();
            return true;
        });
    }


    @Override
    public int getItemCount() {
        return recipeList.size();
    }

    public void setRecipes(List<Recipe> recipes) {
        this.recipeList = recipes;
        notifyDataSetChanged();
    }

    static class RecipeViewHolder extends RecyclerView.ViewHolder {
        TextView name, category;
        ImageView ivFavorite;

        public RecipeViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.tvRecipeName);
            category = itemView.findViewById(R.id.tvRecipeCategory);
            ivFavorite = itemView.findViewById(R.id.ivFavorite);
        }
    }
}
