package com.example.cat_apps_ta.ui.signup

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cat_apps_ta.di.model.sigunp.SignUpRequest
import com.example.cat_apps_ta.di.model.sigunp.SignUpResponse
import com.example.cat_apps_ta.di.repository.MainRepository
import kotlinx.coroutines.launch

class SignUpViewModel(private val repository: MainRepository) : ViewModel() {

    private val _signUpResult = MutableLiveData<Result<SignUpResponse>>()
    val signUpResult : LiveData<Result<SignUpResponse>> get() = _signUpResult

    fun signUp(
        firstName: String,
        lastName: String,
        birthDate: String,
        userName: String,
        email: String,
        password: String,
        role: Int
    ) {
        viewModelScope.launch {
            try {
                val request = SignUpRequest(
                    firstName = firstName,
                    lastName = lastName,
                    birthDate = birthDate,
                    username = userName,
                    email = email,
                    password = password,
                    roleId = role
                )
                val response = repository.registerUser(request)
                _signUpResult.value = Result.success(response)
            } catch (e: Exception) {
                _signUpResult.value = Result.failure(e)
            }
        }
    }

}