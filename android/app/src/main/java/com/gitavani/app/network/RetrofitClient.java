package com.gitavani.app.network;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {
    // 10.0.2.2 is the localhost alias for Android Emulator
    private static final String BASE_URL = "http://13.126.216.84:8080/";
    private static Retrofit retrofit = null;

    public static GitaApi getApi() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit.create(GitaApi.class);
    }
}
