package com.example.cat_apps_ta.ui.guru.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cat_apps_ta.di.model.subject.SubjectResponseItem
import com.example.cat_apps_ta.di.repository.MainRepository
import kotlinx.coroutines.launch

class SubjectViewModel : ViewModel() {

    private val repo = MainRepository()

    val subjectList = MutableLiveData<List<SubjectResponseItem>>()
    val isLoading = MutableLiveData<Boolean>()
    val errorMessage = MutableLiveData<String>()

    fun fetchSubjects() {
        viewModelScope.launch {
            isLoading.value = true
            try {
                val response = repo.getSubjects()
                if (response.isSuccessful && response.body() != null) {
                    subjectList.value = response.body()?.filterNotNull()
                } else {
                    errorMessage.value = response.message()
                }
            } catch (e: Exception) {
                errorMessage.value = e.message ?: "Unknown error"
            } finally {
                isLoading.value = false
            }
        }
    }

}