package com.example.tarifkitabim.utils;

import com.example.tarifkitabim.models.Ingredient;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class JsonUtils {

    private static Gson gson = new Gson();

    public static String ingredientsToJson(List<Ingredient> ingredients) {
        return gson.toJson(ingredients);
    }

    public static List<Ingredient> jsonToIngredients(String json) {
        if (json == null || json.isEmpty()) return new ArrayList<>();
        Type listType = new TypeToken<List<Ingredient>>() {}.getType();
        return gson.fromJson(json, listType);
    }
}
