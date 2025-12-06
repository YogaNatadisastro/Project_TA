package com.example.cat_apps_ta.ui.module

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.cat_apps_ta.di.repository.MainRepository

class UploadModuleViewModelFactory (private val repo: MainRepository) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UploadModuleViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return UploadModuleViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }

}