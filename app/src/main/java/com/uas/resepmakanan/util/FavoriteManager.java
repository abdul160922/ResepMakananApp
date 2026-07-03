package com.uas.resepmakanan.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.uas.resepmakanan.model.Meal;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Menyimpan resep favorit secara lokal di HP memakai SharedPreferences.
 * Data akan hilang kalau aplikasi di-uninstall, tapi tetap tersimpan
 * meskipun aplikasi ditutup atau HP di-restart.
 */
public class FavoriteManager {

    private static final String PREF_NAME = "favorite_recipes_pref";
    private static final String KEY_FAVORITES = "favorite_meals_map";

    private static SharedPreferences getPrefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    /** Ambil semua resep favorit, urut dari yang terakhir ditambahkan */
    public static List<Meal> getAllFavorites(Context context) {
        Map<String, Meal> map = loadMap(context);
        List<Meal> list = new ArrayList<>(map.values());
        java.util.Collections.reverse(list);
        return list;
    }

    public static boolean isFavorite(Context context, String mealId) {
        if (mealId == null) return false;
        return loadMap(context).containsKey(mealId);
    }

    public static void addFavorite(Context context, Meal meal) {
        if (meal == null || meal.getIdMeal() == null) return;
        Map<String, Meal> map = loadMap(context);
        map.put(meal.getIdMeal(), meal);
        saveMap(context, map);
    }

    public static void removeFavorite(Context context, String mealId) {
        if (mealId == null) return;
        Map<String, Meal> map = loadMap(context);
        map.remove(mealId);
        saveMap(context, map);
    }

    /** Toggle status favorit, return status baru (true = sekarang favorit) */
    public static boolean toggleFavorite(Context context, Meal meal) {
        if (meal == null || meal.getIdMeal() == null) return false;
        if (isFavorite(context, meal.getIdMeal())) {
            removeFavorite(context, meal.getIdMeal());
            return false;
        } else {
            addFavorite(context, meal);
            return true;
        }
    }

    private static Map<String, Meal> loadMap(Context context) {
        String json = getPrefs(context).getString(KEY_FAVORITES, null);
        if (json == null) return new LinkedHashMap<>();

        Type type = new TypeToken<LinkedHashMap<String, Meal>>() {}.getType();
        Map<String, Meal> map = new Gson().fromJson(json, type);
        return map != null ? map : new LinkedHashMap<>();
    }

    private static void saveMap(Context context, Map<String, Meal> map) {
        String json = new Gson().toJson(map);
        getPrefs(context).edit().putString(KEY_FAVORITES, json).apply();
    }
}
