package com.uas.resepmakanan.api;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class TranslateApiClient {

    private static final String BASE_URL = "https://api.mymemory.translated.net/";

    private static Retrofit retrofit;

    public static TranslateApiService getService() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit.create(TranslateApiService.class);
    }
}
