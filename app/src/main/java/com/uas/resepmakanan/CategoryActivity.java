package com.uas.resepmakanan;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.uas.resepmakanan.adapter.CategoryAdapter;
import com.uas.resepmakanan.api.ApiClient;
import com.uas.resepmakanan.model.Category;
import com.uas.resepmakanan.model.CategoryResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CategoryActivity extends AppCompatActivity {

    private RecyclerView rvCategories;
    private ProgressBar progressBar;
    private LinearLayout layoutError;
    private CategoryAdapter categoryAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category);

        rvCategories = findViewById(R.id.rvCategories);
        progressBar = findViewById(R.id.progressBar);
        layoutError = findViewById(R.id.layoutError);
        View btnBack = findViewById(R.id.btnBack);
        View btnRetry = findViewById(R.id.btnRetry);

        btnBack.setOnClickListener(v -> finish());
        btnRetry.setOnClickListener(v -> loadCategories());

        categoryAdapter = new CategoryAdapter(category -> {
            // Buka MainActivity dalam mode hasil filter kategori
            Intent intent = new Intent(CategoryActivity.this, MainActivity.class);
            intent.putExtra("filter_category", category.getStrCategory());
            startActivity(intent);
            finish();
        });
        rvCategories.setLayoutManager(new LinearLayoutManager(this));
        rvCategories.setAdapter(categoryAdapter);

        loadCategories();
    }

    private void loadCategories() {
        layoutError.setVisibility(View.GONE);
        progressBar.setVisibility(View.VISIBLE);
        rvCategories.setVisibility(View.GONE);

        ApiClient.getApiService().getCategories().enqueue(new Callback<CategoryResponse>() {
            @Override
            public void onResponse(Call<CategoryResponse> call, Response<CategoryResponse> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null
                        && response.body().getCategories() != null) {
                    List<Category> categories = response.body().getCategories();
                    rvCategories.setVisibility(View.VISIBLE);
                    categoryAdapter.setCategoryList(categories);
                } else {
                    layoutError.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<CategoryResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                layoutError.setVisibility(View.VISIBLE);
            }
        });
    }
}
