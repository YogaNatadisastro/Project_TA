package com.example.cat_apps_ta.utils

import android.app.Application
import com.example.cat_apps_ta.di.api.ApiClient
import com.example.cat_apps_ta.utils.helper.SessionManager

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        val sessionManager = SessionManager(this)
        ApiClient.init(sessionManager)
    }
}