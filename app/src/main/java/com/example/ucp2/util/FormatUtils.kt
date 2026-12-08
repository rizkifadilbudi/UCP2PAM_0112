package com.example.ucp2.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object FormatUtils {
    private val localeId = Locale("id", "ID")

    fun formatRupiah(amount: Int): String {
        val formatter = NumberFormat.getNumberInstance(localeId)
        return "Rp ${formatter.format(amount)}"
    }

    fun formatDateDisplay(isoDate: String?): String {
        if (isoDate.isNullOrBlank()) return "Belum diatur"
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val outputFormat = SimpleDateFormat("dd MMM yyyy", localeId)
            val date = inputFormat.parse(isoDate.take(10))
            if (date != null) outputFormat.format(date) else isoDate
        } catch (_: Exception) {
            isoDate
        }
    }

    fun formatDateTimeDisplay(isoDateTime: String?): String {
        if (isoDateTime.isNullOrBlank()) return "-"
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val outputFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", localeId)
            val date = inputFormat.parse(isoDateTime.take(19))
            if (date != null) outputFormat.format(date) else isoDateTime
        } catch (_: Exception) {
            isoDateTime
        }
    }

    fun millisToIsoDate(millis: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return sdf.format(Date(millis))
    }

    fun isoDateToMillis(isoDate: String?): Long? {
        if (isoDate.isNullOrBlank()) return null
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            sdf.parse(isoDate.take(10))?.time
        } catch (_: Exception) {
            null
        }
    }
}
