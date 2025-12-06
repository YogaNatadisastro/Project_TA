package com.example.cat_apps_ta.utils

import com.example.cat_apps_ta.di.api.ApiService
import com.example.cat_apps_ta.di.model.token.RefreshTokenRequest
import com.example.cat_apps_ta.di.model.token.RefreshTokenResponse
import com.example.cat_apps_ta.utils.helper.SessionManager
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class AuthInterceptor (
    private val sessionManager: SessionManager
) : Interceptor {

    private val refreshRetrofit by lazy {
        Retrofit.Builder()
            .baseUrl(" http://127.0.0.1:5000/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    override fun intercept(chain: Interceptor.Chain): Response {

        var originalRequest = chain.request()
        val accessToken = sessionManager.fetchAccessToken()

        if (accessToken != null) {
            originalRequest = originalRequest.newBuilder()
                .addHeader("Authorization", "Bearer $accessToken")
                .build()
        }

        val response = chain.proceed(originalRequest)
        if (response.code != 401) return response
        response.close()

        val refreshToken = sessionManager.fetchRefreshToken()
            ?: return logoutAndProceedWithoutToken(chain, originalRequest)

        val refreshed = refreshAccessToken(refreshToken)
            ?: return logoutAndProceedWithoutToken(chain, originalRequest)

        sessionManager.updateAccessToken(
            refreshed.accessToken,
            refreshed.expiresAt)

        val newRequest = originalRequest.newBuilder()
            .header("Authorization", "Bearer ${refreshed.accessToken}")
            .build()

        return chain.proceed(newRequest)
    }

    private fun logoutAndProceedWithoutToken(
        chain: Interceptor.Chain,
        request: Request
    ): Response {
        sessionManager.clearSession()
        return chain.proceed(request)
    }

    private fun refreshAccessToken(refreshToken: String): RefreshTokenResponse? {
        return try {
            val call = refreshRetrofit.refreshToken(
                RefreshTokenRequest(refreshToken)
            ).execute()

            if (call.isSuccessful) call.body() else null
        } catch (_: Exception) {
            null
        }
    }
}