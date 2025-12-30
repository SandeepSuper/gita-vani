package com.gitavani.app.network;

import retrofit2.Call;
import retrofit2.http.GET;

public interface GitaApi {
    @GET("api/gita/random")
    Call<Verse> getRandomVerse();
}
