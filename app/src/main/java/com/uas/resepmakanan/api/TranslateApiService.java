package com.uas.resepmakanan.api;

import com.uas.resepmakanan.model.TranslateResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface TranslateApiService {

    // MyMemory Translation API - gratis, tanpa API key
    // langpair format: "en|id" artinya dari Inggris ke Indonesia
    // param "de" (opsional) = email, untuk menaikkan limit harian
    @GET("get")
    Call<TranslateResponse> translate(
            @Query("q") String text,
            @Query("langpair") String langPair,
            @Query("de") String email
    );
}
