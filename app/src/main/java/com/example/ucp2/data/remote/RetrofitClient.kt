package com.example.ucp2.data.remote

import com.example.ucp2.data.local.TokenManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    /**
     * Untuk HP Android fisik via kabel USB:
     * Jalankan perintah `adb reverse tcp:3000 tcp:3000` di terminal laptop,
     * lalu gunakan `http://127.0.0.1:3000/api/v1/`.
     *
     * Jika menggunakan WiFi/Hotspot yang sama tanpa kabel USB,
     * ganti 127.0.0.1 dengan IPv4 laptop (misal `http://192.168.1.10:3000/api/v1/`).
     */
    const val BASE_URL = "http://192.168.100.6:3000/api/v1/"

    fun create(tokenManager: TokenManager): ApiService {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenManager))
            .addInterceptor(loggingInterceptor)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
