package com.example.cat_apps_ta.ui.guru.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.cat_apps_ta.di.api.apiCAT.ApiServiceCAT

class UploadModuleViewModelFactory (private val apiServiceCAT: ApiServiceCAT) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UploadModuleViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return UploadModuleViewModel(apiServiceCAT) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }

}