package com.uas.resepmakanan.util;

import android.os.Handler;
import android.os.Looper;

import com.uas.resepmakanan.api.TranslateApiClient;
import com.uas.resepmakanan.api.TranslateConfig;
import com.uas.resepmakanan.model.TranslateResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Response;

/**
 * Helper untuk menerjemahkan teks panjang (Inggris -> Indonesia) memakai MyMemory API.
 * MyMemory punya batas panjang teks per request, jadi teks dipecah jadi beberapa
 * bagian (chunk) dulu, diterjemahkan satu-satu, baru digabung lagi.
 *
 * Kalau translate gagal (limit API habis / tidak ada internet / request error),
 * otomatis panggil onFailure() supaya UI bisa fallback nampilin teks asli (Inggris).
 */
public class TranslateManager {

    private static final int MAX_CHUNK_LENGTH = 450;
    private static final ExecutorService executor = Executors.newSingleThreadExecutor();
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    public interface TranslateCallback {
        void onSuccess(String translatedText);
        void onFailure();
    }

    public static void translateToIndonesian(String originalText, TranslateCallback callback) {
        if (originalText == null || originalText.trim().isEmpty()) {
            mainHandler.post(callback::onFailure);
            return;
        }

        executor.execute(() -> {
            try {
                List<String> chunks = splitIntoChunks(originalText, MAX_CHUNK_LENGTH);
                StringBuilder result = new StringBuilder();

                for (String chunk : chunks) {
                    String email = TranslateConfig.CONTACT_EMAIL;
                    String emailParam = (email != null && !email.trim().isEmpty()) ? email : null;

                    Response<TranslateResponse> response = TranslateApiClient.getService()
                            .translate(chunk, "en|id", emailParam)
                            .execute();

                    if (response.isSuccessful()
                            && response.body() != null
                            && response.body().getResponseData() != null
                            && response.body().getResponseData().getTranslatedText() != null
                            && !isQuotaExceededMessage(response.body().getResponseData().getTranslatedText())) {
                        result.append(response.body().getResponseData().getTranslatedText());
                        if (!chunk.endsWith("\n")) result.append(" ");
                    } else {
                        throw new RuntimeException("Translate gagal untuk salah satu bagian teks");
                    }
                }

                String finalText = result.toString().trim();
                mainHandler.post(() -> callback.onSuccess(finalText));

            } catch (Exception e) {
                mainHandler.post(callback::onFailure);
            }
        });
    }

    /** MyMemory kadang tetap balikin HTTP 200 tapi isinya pesan peringatan limit habis */
    private static boolean isQuotaExceededMessage(String text) {
        String lower = text.toLowerCase();
        return lower.contains("mymemory warning")
                || lower.contains("quota")
                || lower.contains("limit");
    }

    /** Memecah teks panjang jadi beberapa bagian kecil di batas kalimat/baris terdekat */
    private static List<String> splitIntoChunks(String text, int maxLen) {
        List<String> chunks = new ArrayList<>();
        String[] pieces = text.split("(?<=\\.)\\s+|\\n+");
        StringBuilder current = new StringBuilder();

        for (String piece : pieces) {
            if (piece.trim().isEmpty()) continue;

            if (current.length() + piece.length() + 1 > maxLen) {
                if (current.length() > 0) {
                    chunks.add(current.toString().trim());
                    current = new StringBuilder();
                }
                // kalau satu potongan kalimat masih lebih panjang dari batas, potong paksa
                while (piece.length() > maxLen) {
                    chunks.add(piece.substring(0, maxLen));
                    piece = piece.substring(maxLen);
                }
            }
            current.append(piece).append(" ");
        }
        if (current.length() > 0) chunks.add(current.toString().trim());

        return chunks;
    }
}
