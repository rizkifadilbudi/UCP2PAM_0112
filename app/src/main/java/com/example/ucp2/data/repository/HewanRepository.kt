package com.example.ucp2.data.repository

import com.example.ucp2.data.local.TokenManager
import com.example.ucp2.data.model.ErrorParser
import com.example.ucp2.data.model.Hewan
import com.example.ucp2.data.model.HewanRequest
import com.example.ucp2.data.remote.ApiService
import com.example.ucp2.util.Resource
import retrofit2.Response
import java.io.IOException

class HewanRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    suspend fun getAllHewan(): Resource<List<Hewan>> = safeAuthorizedCall(
        call = { apiService.getAllHewan() },
        transform = { it.data }
    )

    suspend fun getHewanById(id: Int): Resource<Hewan> = safeAuthorizedCall(
        call = { apiService.getHewanById(id) },
        transform = { body ->
            body.data ?: throw IllegalStateException("Data hewan tidak ditemukan")
        }
    )

    suspend fun createHewan(request: HewanRequest): Resource<Hewan> = safeAuthorizedCall(
        call = { apiService.createHewan(request) },
        transform = { body ->
            body.data ?: throw IllegalStateException("Gagal membaca data hewan yang dibuat")
        }
    )

    suspend fun updateHewan(id: Int, request: HewanRequest): Resource<Hewan> = safeAuthorizedCall(
        call = { apiService.updateHewan(id, request) },
        transform = { body ->
            body.data ?: throw IllegalStateException("Gagal membaca data hewan yang diperbarui")
        }
    )

    suspend fun deleteHewan(id: Int): Resource<String> = safeAuthorizedCall(
        call = { apiService.deleteHewan(id) },
        transform = { body -> body.message ?: "Data hewan berhasil dihapus" }
    )

    private suspend fun <T, R> safeAuthorizedCall(
        call: suspend () -> Response<T>,
        transform: (T) -> R
    ): Resource<R> {
        return try {
            val response = call()
            when {
                response.isSuccessful && response.body() != null -> {
                    Resource.Success(transform(response.body()!!))
                }
                response.code() == 401 || response.code() == 403 -> {
                    tokenManager.clearSession()
                    val msg = ErrorParser.parse(
                        response.errorBody()?.string(),
                        "Sesi Anda telah berakhir. Silakan login kembali."
                    )
                    Resource.Error(msg, isUnauthorized = true)
                }
                else -> {
                    val msg = ErrorParser.parse(
                        response.errorBody()?.string(),
                        "Permintaan gagal (${response.code()})"
                    )
                    Resource.Error(msg)
                }
            }
        } catch (_: IOException) {
            Resource.Error("Tidak dapat terhubung ke server. Pastikan backend berjalan dan koneksi HP aktif.")
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Terjadi kesalahan tidak terduga")
        }
    }
}
