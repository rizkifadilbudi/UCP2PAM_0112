package com.example.ucp2.data.model

import com.google.gson.Gson

data class ValidationErrorItem(
    val msg: String? = null,
    val path: String? = null
)

data class ApiErrorResponse(
    val success: Boolean? = null,
    val message: String? = null,
    val errors: List<ValidationErrorItem>? = null
)

object ErrorParser {
    private val gson = Gson()

    fun parse(errorBody: String?, fallback: String = "Terjadi kesalahan pada server"): String {
        if (errorBody.isNullOrBlank()) return fallback
        return try {
            val parsed = gson.fromJson(errorBody, ApiErrorResponse::class.java)
            when {
                !parsed?.errors.isNullOrEmpty() -> {
                    parsed.errors.mapNotNull { it.msg }.distinct().joinToString("\n")
                        .ifBlank { fallback }
                }
                !parsed?.message.isNullOrBlank() -> parsed.message
                else -> fallback
            }
        } catch (_: Exception) {
            fallback
        }
    }
}
