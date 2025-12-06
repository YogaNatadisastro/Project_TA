package com.example.cat_apps_ta.utils.helper

import okhttp3.ResponseBody
import org.json.JSONObject

object Helper {

    fun safeReadErrorBody(errorBody: ResponseBody?): String {
        if (errorBody == null) return "Unknown error (no body)"

        return try {
            val raw = errorBody.string()

            val preview = if (raw.length > 1000) raw.substring(0, 1000) + "..(truncated)"
            else raw

            try {
                val json = JSONObject(raw)
                when {
                    json.has("error") -> json.optString("error")
                    json.has("message") -> json.optString("message")
                    json.has("details") -> json.optString("details")
                    else -> preview
                }
            } catch (je: Exception) {
                preview
            }
        } catch (io: java.io.IOException) {
            "Cannot read error body: ${io.message}"
        } catch (t: Throwable) {
            "Unknown error reading error body"
        }
    }

    fun validateInput(
        firstName: String,
        lastName: String,
        birthDate: String,
        username: String,
        email: String,
        password: String
    ): String? {

        val validations = listOf(
            firstName to "Nama depan tidak boleh kosong",
            lastName to "Nama belakang tidak boleh kosong",
            birthDate to "Tanggal lahir tidak boleh kosong",
            username to "Username tidak boleh kosong",
            email to "Email tidak boleh kosong",
            password to "Password tidak boleh kosong"
        )

        validations.forEach { (value, error)  ->
            if (value.isBlank()) return error
        }

        if (!email.contains("@") || !email.contains(".")) return "Email tidak valid"
        if (password.length < 6) return "Password minimal 6 Karakter"

        return null
    }
}