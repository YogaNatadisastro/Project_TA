package com.example.cat_apps_ta.ui.guru.classroomTeacher

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.cat_apps_ta.di.repository.MainRepository
import com.example.cat_apps_ta.ui.guru.viewModel.ClassroomViewModel

class ClassroomViewModelFactory (
    private val repo: MainRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ClassroomViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ClassroomViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}