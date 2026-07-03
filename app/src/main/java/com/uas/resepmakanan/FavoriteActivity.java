package com.uas.resepmakanan;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.uas.resepmakanan.adapter.FavoriteAdapter;
import com.uas.resepmakanan.model.Meal;
import com.uas.resepmakanan.util.FavoriteManager;

import java.util.List;

public class FavoriteActivity extends AppCompatActivity {

    private RecyclerView rvFavorites;
    private LinearLayout layoutEmpty;
    private FavoriteAdapter favoriteAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorite);

        rvFavorites = findViewById(R.id.rvFavorites);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        View btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        favoriteAdapter = new FavoriteAdapter(new FavoriteAdapter.OnFavoriteActionListener() {
            @Override
            public void onItemClick(Meal meal) {
                Intent intent = new Intent(FavoriteActivity.this, DetailActivity.class);
                intent.putExtra("meal_id", meal.getIdMeal());
                startActivity(intent);
            }

            @Override
            public void onDeleteClick(Meal meal) {
                confirmDelete(meal);
            }
        });

        rvFavorites.setLayoutManager(new LinearLayoutManager(this));
        rvFavorites.setAdapter(favoriteAdapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Muat ulang tiap kali halaman ini kebuka, biar update kalau ada
        // favorit baru ditambah/dihapus dari halaman Detail
        loadFavorites();
    }

    private void confirmDelete(Meal meal) {
        new AlertDialog.Builder(this)
                .setTitle("Hapus dari Favorit?")
                .setMessage("\"" + meal.getStrMeal() + "\" akan dihapus dari daftar resep favorit kamu.")
                .setPositiveButton("Hapus", (dialog, which) -> {
                    FavoriteManager.removeFavorite(this, meal.getIdMeal());
                    loadFavorites();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void loadFavorites() {
        List<Meal> favorites = FavoriteManager.getAllFavorites(this);
        if (favorites.isEmpty()) {
            rvFavorites.setVisibility(View.GONE);
            layoutEmpty.setVisibility(View.VISIBLE);
        } else {
            rvFavorites.setVisibility(View.VISIBLE);
            layoutEmpty.setVisibility(View.GONE);
            favoriteAdapter.setMealList(favorites);
        }
    }
}
