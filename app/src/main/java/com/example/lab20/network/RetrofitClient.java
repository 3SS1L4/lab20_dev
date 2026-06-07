package com.example.lab20.network;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {
    // Ton IP Wi-Fi : 192.168.100.9 (pour téléphone réel)
    // Adresse spéciale : 10.0.2.2 (pour émulateur)
    private static final String BASE_URL = "http://192.168.100.9/numberbook-api/api/"; 
    private static Retrofit retrofit = null;

    public static ContactApi getInstance() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit.create(ContactApi.class);
    }
}
