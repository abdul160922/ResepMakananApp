package com.uas.resepmakanan.model;

import com.google.gson.annotations.SerializedName;

public class TranslateResponse {

    @SerializedName("responseData")
    private ResponseData responseData;

    @SerializedName("responseStatus")
    private String responseStatus;

    public ResponseData getResponseData() { return responseData; }
    public String getResponseStatus() { return responseStatus; }

    public static class ResponseData {
        @SerializedName("translatedText")
        private String translatedText;

        public String getTranslatedText() { return translatedText; }
    }
}
