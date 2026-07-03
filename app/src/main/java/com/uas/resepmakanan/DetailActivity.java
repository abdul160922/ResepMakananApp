package com.uas.resepmakanan;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.widget.NestedScrollView;

import com.bumptech.glide.Glide;
import com.uas.resepmakanan.api.ApiClient;
import com.uas.resepmakanan.model.Meal;
import com.uas.resepmakanan.model.MealResponse;
import com.uas.resepmakanan.util.FavoriteManager;
import com.uas.resepmakanan.util.TranslateCache;
import com.uas.resepmakanan.util.TranslateManager;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DetailActivity extends AppCompatActivity {

    private NestedScrollView scrollContent;
    private ProgressBar progressBar;
    private View layoutError;
    private ImageView ivMealImage;
    private TextView tvMealName, tvMealCategory, tvMealArea, tvIngredients, tvInstructions;
    private TextView btnLangId, btnLangEn, tvTranslateStatus, btnFavorite;
    private Button btnWatchVideo, btnRetry;
    private View btnBack;

    private String mealId;
    private String youtubeUrl;
    private Meal currentMeal;

    // Teks asli (Inggris) & hasil terjemahan (Indonesia, null kalau belum/gagal)
    private String originalIngredients, originalInstructions;
    private String translatedIngredients, translatedInstructions;
    private boolean showingIndonesian = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        mealId = getIntent().getStringExtra("meal_id");

        initViews();

        btnBack.setOnClickListener(v -> finish());
        btnRetry.setOnClickListener(v -> loadMealDetail());

        btnFavorite.setOnClickListener(v -> toggleFavorite());
        btnLangId.setOnClickListener(v -> switchLanguage(true));
        btnLangEn.setOnClickListener(v -> switchLanguage(false));
        btnWatchVideo.setOnClickListener(v -> {
            if (!TextUtils.isEmpty(youtubeUrl)) {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(youtubeUrl)));
            }
        });

        loadMealDetail();
    }

    private void initViews() {
        scrollContent = findViewById(R.id.scrollContent);
        progressBar = findViewById(R.id.progressBar);
        layoutError = findViewById(R.id.layoutError);
        ivMealImage = findViewById(R.id.ivMealImage);
        tvMealName = findViewById(R.id.tvMealName);
        tvMealCategory = findViewById(R.id.tvMealCategory);
        tvMealArea = findViewById(R.id.tvMealArea);
        tvIngredients = findViewById(R.id.tvIngredients);
        tvInstructions = findViewById(R.id.tvInstructions);
        btnLangId = findViewById(R.id.btnLangId);
        btnLangEn = findViewById(R.id.btnLangEn);
        tvTranslateStatus = findViewById(R.id.tvTranslateStatus);
        btnFavorite = findViewById(R.id.btnFavorite);
        btnWatchVideo = findViewById(R.id.btnWatchVideo);
        btnRetry = findViewById(R.id.btnRetry);
        btnBack = findViewById(R.id.btnBack);
    }

    private void loadMealDetail() {
        if (TextUtils.isEmpty(mealId)) {
            showError();
            return;
        }

        showLoading();

        ApiClient.getApiService().getMealDetail(mealId).enqueue(new Callback<MealResponse>() {
            @Override
            public void onResponse(Call<MealResponse> call, Response<MealResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Meal> meals = response.body().getMeals();
                    if (meals != null && !meals.isEmpty()) {
                        bindMeal(meals.get(0));
                        showContent();
                    } else {
                        showError();
                    }
                } else {
                    showError();
                }
            }

            @Override
            public void onFailure(Call<MealResponse> call, Throwable t) {
                showError();
            }
        });
    }

    private void bindMeal(Meal meal) {
        currentMeal = meal;

        tvMealName.setText(meal.getStrMeal());
        tvMealCategory.setText(meal.getStrCategory());
        tvMealArea.setText("🌍 " + meal.getStrArea());

        StringBuilder sb = new StringBuilder();
        for (String ing : meal.getIngredientList()) {
            sb.append(ing).append("\n");
        }
        originalIngredients = sb.toString().trim();
        originalInstructions = meal.getStrInstructions();
        translatedIngredients = null;
        translatedInstructions = null;
        showingIndonesian = false;

        tvIngredients.setText(originalIngredients);
        tvInstructions.setText(originalInstructions);
        updateLangButtonStyle();

        Glide.with(this)
                .load(meal.getStrMealThumb())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .into(ivMealImage);

        youtubeUrl = meal.getStrYoutube();
        btnWatchVideo.setVisibility(!TextUtils.isEmpty(youtubeUrl) ? View.VISIBLE : View.GONE);

        updateFavoriteIcon();
        startAutoTranslate();
    }

    // ---------- FITUR FAVORIT ----------

    private void updateFavoriteIcon() {
        if (currentMeal == null) return;
        boolean isFav = FavoriteManager.isFavorite(this, currentMeal.getIdMeal());
        btnFavorite.setText(isFav ? "★" : "☆");
    }

    private void toggleFavorite() {
        if (currentMeal == null) return;
        boolean nowFavorite = FavoriteManager.toggleFavorite(this, currentMeal);
        btnFavorite.setText(nowFavorite ? "★" : "☆");
        Toast.makeText(this,
                nowFavorite ? "Ditambahkan ke Resep Favorit" : "Dihapus dari Resep Favorit",
                Toast.LENGTH_SHORT).show();
    }

    // ---------- FITUR TRANSLATE (dengan cache lokal) ----------

    private void startAutoTranslate() {
        String cacheKeyIng = "ing_" + mealId;
        String cacheKeyIns = "ins_" + mealId;

        // Cek cache dulu, biar gak translate ulang resep yang sama & hemat kuota API
        String cachedIng = TranslateCache.get(this, cacheKeyIng);
        String cachedIns = TranslateCache.get(this, cacheKeyIns);

        if (cachedIng != null && cachedIns != null) {
            translatedIngredients = cachedIng;
            translatedInstructions = cachedIns;
            tvTranslateStatus.setVisibility(View.GONE);
            switchLanguage(true);
            return;
        }

        tvTranslateStatus.setVisibility(View.VISIBLE);
        tvTranslateStatus.setText("Menerjemahkan ke Bahasa Indonesia...");

        final boolean[] done = new boolean[2];
        final boolean[] success = new boolean[2];

        TranslateManager.translateToIndonesian(originalIngredients, new TranslateManager.TranslateCallback() {
            @Override
            public void onSuccess(String translatedText) {
                translatedIngredients = translatedText;
                TranslateCache.save(DetailActivity.this, cacheKeyIng, translatedText);
                done[0] = true;
                success[0] = true;
                onTranslatePartDone(done, success);
            }

            @Override
            public void onFailure() {
                done[0] = true;
                success[0] = false;
                onTranslatePartDone(done, success);
            }
        });

        TranslateManager.translateToIndonesian(originalInstructions, new TranslateManager.TranslateCallback() {
            @Override
            public void onSuccess(String translatedText) {
                translatedInstructions = translatedText;
                TranslateCache.save(DetailActivity.this, cacheKeyIns, translatedText);
                done[1] = true;
                success[1] = true;
                onTranslatePartDone(done, success);
            }

            @Override
            public void onFailure() {
                done[1] = true;
                success[1] = false;
                onTranslatePartDone(done, success);
            }
        });
    }

    private void onTranslatePartDone(boolean[] done, boolean[] success) {
        if (!done[0] || !done[1]) return; // tunggu dua-duanya (bahan & instruksi) selesai

        if (success[0] && success[1]) {
            tvTranslateStatus.setVisibility(View.GONE);
            switchLanguage(true); // otomatis tampilkan versi Indonesia begitu siap
        } else {
            tvTranslateStatus.setText("Terjemahan tidak tersedia (limit API tercapai/koneksi gagal), menampilkan Bahasa Inggris");
        }
    }

    private void switchLanguage(boolean toIndonesian) {
        if (toIndonesian) {
            if (translatedIngredients == null || translatedInstructions == null) {
                Toast.makeText(this, "Terjemahan belum siap atau gagal dimuat", Toast.LENGTH_SHORT).show();
                return;
            }
            showingIndonesian = true;
            tvIngredients.setText(translatedIngredients);
            tvInstructions.setText(translatedInstructions);
        } else {
            showingIndonesian = false;
            tvIngredients.setText(originalIngredients);
            tvInstructions.setText(originalInstructions);
        }
        updateLangButtonStyle();
    }

    private void updateLangButtonStyle() {
        if (showingIndonesian) {
            btnLangId.setBackgroundResource(R.drawable.bg_category_chip);
            btnLangId.setTextColor(getResources().getColor(R.color.white));
            btnLangEn.setBackgroundResource(R.drawable.bg_lang_inactive);
            btnLangEn.setTextColor(getResources().getColor(R.color.text_secondary));
        } else {
            btnLangEn.setBackgroundResource(R.drawable.bg_category_chip);
            btnLangEn.setTextColor(getResources().getColor(R.color.white));
            btnLangId.setBackgroundResource(R.drawable.bg_lang_inactive);
            btnLangId.setTextColor(getResources().getColor(R.color.text_secondary));
        }
    }

    // ---------- STATE TAMPILAN ----------

    private void showLoading() {
        layoutError.setVisibility(View.GONE);
        scrollContent.setVisibility(View.GONE);
        progressBar.setVisibility(View.VISIBLE);
    }

    private void showContent() {
        progressBar.setVisibility(View.GONE);
        layoutError.setVisibility(View.GONE);
        scrollContent.setVisibility(View.VISIBLE);
    }

    private void showError() {
        progressBar.setVisibility(View.GONE);
        scrollContent.setVisibility(View.GONE);
        layoutError.setVisibility(View.VISIBLE);
    }
}
