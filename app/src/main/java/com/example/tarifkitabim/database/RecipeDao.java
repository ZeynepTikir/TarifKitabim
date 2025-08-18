package com.example.tarifkitabim.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.tarifkitabim.models.Recipe;

import java.util.List;

@Dao
public interface RecipeDao {

    @Insert
    void insertRecipe(Recipe recipe);
    @Update
    void updateRecipe(Recipe recipe);
    @Delete
    void deleteRecipe(Recipe recipe);

    @Query("SELECT * FROM recipes WHERE id = :id LIMIT 1")
    Recipe getRecipeById(int id);

    @Query("SELECT * FROM recipes ORDER BY id DESC")
    List<Recipe> getAllRecipes();

    @Query("SELECT * FROM recipes WHERE favorite = 1 ORDER BY id DESC")
    List<Recipe> getFavoriteRecipes();

    @Query("SELECT * FROM recipes WHERE category = :category")
    List<Recipe> getRecipesByCategory(String category);


    @Query("DELETE FROM recipes WHERE id = :id")
    void deleteRecipeById(int id);

}
