package com.example.ucp2.di

import android.content.Context
import com.example.ucp2.data.local.TokenManager
import com.example.ucp2.data.remote.ApiService
import com.example.ucp2.data.remote.RetrofitClient
import com.example.ucp2.data.repository.AuthRepository
import com.example.ucp2.data.repository.HewanRepository

class AppContainer(context: Context) {
    val tokenManager: TokenManager = TokenManager(context.applicationContext)
    val apiService: ApiService = RetrofitClient.create(tokenManager)
    val authRepository: AuthRepository = AuthRepository(apiService, tokenManager)
    val hewanRepository: HewanRepository = HewanRepository(apiService, tokenManager)
}
