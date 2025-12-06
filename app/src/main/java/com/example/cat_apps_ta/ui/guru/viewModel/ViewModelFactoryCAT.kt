package com.example.cat_apps_ta.ui.guru.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.cat_apps_ta.di.api.ApiService
import com.example.cat_apps_ta.di.api.apiCAT.ApiServiceCAT
import com.example.cat_apps_ta.di.repository.MainRepository
import com.example.cat_apps_ta.ui.exam.ExamViewModel
import com.example.cat_apps_ta.ui.module.UploadModuleViewModel

@Suppress("UNCHECKED_CAST")
class ViewModelFactoryCAT(
    private val repo: MainRepository,
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(ExamViewModel::class.java) -> {
                ExamViewModel(repo) as T
            }
            modelClass.isAssignableFrom(UploadModuleViewModel::class.java) -> {
                UploadModuleViewModel(repo) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }

}