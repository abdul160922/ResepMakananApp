package com.uas.resepmakanan.api;

import com.uas.resepmakanan.model.CategoryResponse;
import com.uas.resepmakanan.model.MealResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface ApiService {

    // Cari resep berdasarkan nama (fitur search)
    @GET("search.php")
    Call<MealResponse> searchMeals(@Query("s") String name);

    // Ambil daftar resep berdasarkan huruf awal (untuk tampilan awal/default)
    @GET("search.php")
    Call<MealResponse> listByFirstLetter(@Query("f") String letter);

    // Ambil detail resep berdasarkan ID
    @GET("lookup.php")
    Call<MealResponse> getMealDetail(@Query("i") String id);

    // Ambil semua kategori makanan
    @GET("categories.php")
    Call<CategoryResponse> getCategories();

    // Filter resep berdasarkan kategori
    @GET("filter.php")
    Call<MealResponse> filterByCategory(@Query("c") String category);
}
