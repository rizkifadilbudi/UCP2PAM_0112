package com.example.ucp2.data.repository

import com.example.ucp2.data.local.TokenManager
import com.example.ucp2.data.model.ErrorParser
import com.example.ucp2.data.model.LoginRequest
import com.example.ucp2.data.model.LoginResponse
import com.example.ucp2.data.model.RegisterRequest
import com.example.ucp2.data.model.RegisterResponse
import com.example.ucp2.data.remote.ApiService
import com.example.ucp2.util.Resource
import kotlinx.coroutines.flow.Flow
import java.io.IOException

class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    val tokenFlow: Flow<String?> = tokenManager.tokenFlow
    val usernameFlow: Flow<String?> = tokenManager.usernameFlow

    suspend fun login(email: String, password: String): Resource<LoginResponse> {
        return try {
            val response = apiService.login(LoginRequest(email.trim(), password))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                tokenManager.saveSession(
                    token = body.token,
                    userId = body.user.id,
                    username = body.user.username
                )
                Resource.Success(body)
            } else {
                val msg = ErrorParser.parse(
                    response.errorBody()?.string(),
                    "Login gagal (${response.code()})"
                )
                Resource.Error(msg)
            }
        } catch (_: IOException) {
            Resource.Error("Tidak dapat terhubung ke server. Pastikan backend berjalan dan koneksi HP aktif.")
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Terjadi kesalahan tidak terduga")
        }
    }

    suspend fun register(username: String, email: String, password: String): Resource<RegisterResponse> {
        return try {
            val response = apiService.register(
                RegisterRequest(
                    username = username.trim(),
                    email = email.trim(),
                    password = password
                )
            )
            if (response.isSuccessful && response.body() != null) {
                Resource.Success(response.body()!!)
            } else {
                val msg = ErrorParser.parse(
                    response.errorBody()?.string(),
                    "Registrasi gagal (${response.code()})"
                )
                Resource.Error(msg)
            }
        } catch (_: IOException) {
            Resource.Error("Tidak dapat terhubung ke server. Pastikan backend berjalan dan koneksi HP aktif.")
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Terjadi kesalahan tidak terduga")
        }
    }

    suspend fun logout() {
        tokenManager.clearSession()
    }
}
