package com.example.cat_apps_ta.ui.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cat_apps_ta.di.model.login.LoginRequest
import com.example.cat_apps_ta.di.model.login.LoginResponse
import com.example.cat_apps_ta.di.repository.MainRepository
import kotlinx.coroutines.launch

class LoginViewModel(private val repository: MainRepository): ViewModel() {

    private val _loginResult = MutableLiveData<Result<LoginResponse>>()
    val loginResult: LiveData<Result<LoginResponse>> get() = _loginResult

    fun login(email: String, password: String) {
        viewModelScope.launch {
            try {
                val response = repository.loginUser(LoginRequest(email, password))
                _loginResult.value = Result.success(response)
            } catch (e: Exception) {
                _loginResult.value = Result.failure(e)
            }
        }
    }
}