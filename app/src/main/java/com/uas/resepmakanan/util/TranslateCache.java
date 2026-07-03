package com.uas.resepmakanan.util;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Cache hasil terjemahan secara lokal di HP. Kalau resep yang sama pernah
 * diterjemahkan sebelumnya, hasilnya diambil dari cache tanpa perlu panggil
 * API translate lagi — menghemat kuota harian MyMemory API.
 */
public class TranslateCache {

    private static final String PREF_NAME = "translate_cache_pref";

    private static SharedPreferences getPrefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static String get(Context context, String key) {
        return getPrefs(context).getString(key, null);
    }

    public static void save(Context context, String key, String translatedText) {
        getPrefs(context).edit().putString(key, translatedText).apply();
    }
}
