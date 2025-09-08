package com.example.cat_apps_ta.ui.signup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.cat_apps_ta.di.repository.MainRepository

@Suppress("UNCHECKED_CAST")
class SignUpViewModelFactory (private val repository: MainRepository)
    : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SignUpViewModel::class.java)) {
            return SignUpViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel Class")
    }
}