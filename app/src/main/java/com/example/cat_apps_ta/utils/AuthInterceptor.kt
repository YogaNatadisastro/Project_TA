package com.example.cat_apps_ta.utils

import com.example.cat_apps_ta.helper.SessionManager
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor (private val sessionManager: SessionManager): Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val requestBuilder = chain.request().newBuilder()
        sessionManager.fetchAuthToken()?.let {
            requestBuilder.addHeader("Authorization", "Bearer $it")
        }
        return chain.proceed(requestBuilder.build())
    }
}