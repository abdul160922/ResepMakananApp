package com.uas.resepmakanan;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.uas.resepmakanan.adapter.MealAdapter;
import com.uas.resepmakanan.api.ApiClient;
import com.uas.resepmakanan.model.Meal;
import com.uas.resepmakanan.model.MealResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private RecyclerView rvMeals;
    private ProgressBar progressBar;
    private SwipeRefreshLayout swipeRefresh;
    private LinearLayout layoutError;
    private TextView tvErrorMessage, tvEmpty, btnRetry, btnCategory, btnFavorite, btnSearch;
    private EditText etSearch;

    private MealAdapter mealAdapter;
    private String currentKeyword = null; // null = default listing, non-null = hasil search

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupRecyclerView();
        setupListeners();

        String filterCategory = getIntent().getStringExtra("filter_category");
        if (!TextUtils.isEmpty(filterCategory)) {
            filterByCategory(filterCategory);
        } else {
            loadDefaultMeals();
        }
    }

    private void initViews() {
        rvMeals = findViewById(R.id.rvMeals);
        progressBar = findViewById(R.id.progressBar);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        layoutError = findViewById(R.id.layoutError);
        tvErrorMessage = findViewById(R.id.tvErrorMessage);
        tvEmpty = findViewById(R.id.tvEmpty);
        btnRetry = findViewById(R.id.btnRetry);
        etSearch = findViewById(R.id.etSearch);
        btnSearch = findViewById(R.id.btnSearch);
        btnCategory = findViewById(R.id.btnCategory);
        btnFavorite = findViewById(R.id.btnFavorite);
    }

    private void setupRecyclerView() {
        mealAdapter = new MealAdapter(meal -> {
            Intent intent = new Intent(MainActivity.this, DetailActivity.class);
            intent.putExtra("meal_id", meal.getIdMeal());
            startActivity(intent);
        });
        rvMeals.setLayoutManager(new LinearLayoutManager(this));
        rvMeals.setAdapter(mealAdapter);
    }

    private void setupListeners() {
        btnRetry.setOnClickListener(v -> {
            if (currentKeyword == null) loadDefaultMeals();
            else searchMeals(currentKeyword);
        });

        swipeRefresh.setOnRefreshListener(() -> {
            if (currentKeyword == null) loadDefaultMeals();
            else searchMeals(currentKeyword);
        });

        btnCategory.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, CategoryActivity.class)));

        btnFavorite.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, FavoriteActivity.class)));

        btnSearch.setOnClickListener(v -> performSearch());

        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                    (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                performSearch();
                return true;
            }
            return false;
        });
    }

    private void performSearch() {
        String keyword = etSearch.getText().toString().trim();
        if (TextUtils.isEmpty(keyword)) {
            loadDefaultMeals();
        } else {
            searchMeals(keyword);
        }
    }

    /** Menampilkan daftar resep default (list awal) menggunakan huruf 'a' */
    private void loadDefaultMeals() {
        currentKeyword = null;
        showLoading();

        ApiClient.getApiService().listByFirstLetter("a").enqueue(new Callback<MealResponse>() {
            @Override
            public void onResponse(Call<MealResponse> call, Response<MealResponse> response) {
                handleMealResponse(response);
            }

            @Override
            public void onFailure(Call<MealResponse> call, Throwable t) {
                showError();
            }
        });
    }

    /** Menampilkan resep hasil filter berdasarkan kategori yang dipilih di CategoryActivity */
    private void filterByCategory(String category) {
        currentKeyword = null;
        showLoading();

        ApiClient.getApiService().filterByCategory(category).enqueue(new Callback<MealResponse>() {
            @Override
            public void onResponse(Call<MealResponse> call, Response<MealResponse> response) {
                handleMealResponse(response);
            }

            @Override
            public void onFailure(Call<MealResponse> call, Throwable t) {
                showError();
            }
        });
    }

    /** Fitur pencarian resep berdasarkan nama */
    private void searchMeals(String keyword) {
        currentKeyword = keyword;
        showLoading();

        ApiClient.getApiService().searchMeals(keyword).enqueue(new Callback<MealResponse>() {
            @Override
            public void onResponse(Call<MealResponse> call, Response<MealResponse> response) {
                handleMealResponse(response);
            }

            @Override
            public void onFailure(Call<MealResponse> call, Throwable t) {
                showError();
            }
        });
    }

    private void handleMealResponse(Response<MealResponse> response) {
        swipeRefresh.setRefreshing(false);
        progressBar.setVisibility(android.view.View.GONE);

        if (response.isSuccessful() && response.body() != null) {
            List<Meal> meals = response.body().getMeals();
            if (meals == null || meals.isEmpty()) {
                showEmpty();
            } else {
                showContent();
                mealAdapter.setMealList(meals);
            }
        } else {
            showError();
        }
    }

    private void showLoading() {
        layoutError.setVisibility(android.view.View.GONE);
        tvEmpty.setVisibility(android.view.View.GONE);
        rvMeals.setVisibility(android.view.View.GONE);
        if (!swipeRefresh.isRefreshing()) {
            progressBar.setVisibility(android.view.View.VISIBLE);
        }
    }

    private void showContent() {
        layoutError.setVisibility(android.view.View.GONE);
        tvEmpty.setVisibility(android.view.View.GONE);
        rvMeals.setVisibility(android.view.View.VISIBLE);
    }

    private void showEmpty() {
        rvMeals.setVisibility(android.view.View.GONE);
        layoutError.setVisibility(android.view.View.GONE);
        tvEmpty.setVisibility(android.view.View.VISIBLE);
    }

    private void showError() {
        swipeRefresh.setRefreshing(false);
        progressBar.setVisibility(android.view.View.GONE);
        rvMeals.setVisibility(android.view.View.GONE);
        tvEmpty.setVisibility(android.view.View.GONE);
        layoutError.setVisibility(android.view.View.VISIBLE);
        tvErrorMessage.setText(R.string.error_message);
    }
}
