package com.example.cat_apps_ta.ui.guru.viewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cat_apps_ta.di.model.classroom.Classroom
import com.example.cat_apps_ta.di.model.question.JobIdGenerateQuestions
import com.example.cat_apps_ta.di.model.question.QuestionDeleteResponseItem
import com.example.cat_apps_ta.di.model.question.QuestionGeneratedRequest
import com.example.cat_apps_ta.di.model.question.QuestionListResponseItem
import com.example.cat_apps_ta.di.repository.MainRepository
import com.example.cat_apps_ta.utils.Resource
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class GenerateQuestionViewModel (private val repo: MainRepository) : ViewModel() {

    private val _jobId = MutableLiveData<Resource<JobIdGenerateQuestions>>()
    val jobId: LiveData<Resource<JobIdGenerateQuestions>> = _jobId

    private val _questions = MutableLiveData<List<QuestionListResponseItem>>()
    val questionsItem: LiveData<List<QuestionListResponseItem>> = _questions

    private val _status = MutableLiveData<String>()
    val status: LiveData<String> get() = _status

    private val _deleteResult = MutableLiveData<QuestionDeleteResponseItem>()
    val deleteResult: LiveData<QuestionDeleteResponseItem> get() = _deleteResult

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private var currentClassroomId: Int = 0

    fun setClassroomId(classroomId: Int) {
        currentClassroomId = classroomId
    }

    fun generateQuestions(request: QuestionGeneratedRequest) {
        viewModelScope.launch {
            _isLoading.value = true
            _jobId.value = Resource.Loading
            try {
                val response = repo.generateQuestions(request)
                if (response.isSuccessful) {
                    response.body()?.let { body ->
                        _jobId.value = Resource.Success(body)
                        body.jobId?.let { id ->
                            checkJobStatus(id)
                        }
                    } ?: run {
                        _isLoading.value = false
                        _jobId.value = Resource.Error("Response body kosong")
                    }
                } else {
                    _isLoading.value = false
                    _jobId.value = Resource.Error("Error: ${response.code()} - ${response.message()}")
                }
            } catch (e: Exception) {
                _isLoading.value = false
                _jobId.value = Resource.Error(e.message ?: "Terjadi Kesalahan")
            }
        }
    }

    fun checkJobStatus(jobId: String) {
        viewModelScope.launch {
            while (true) {
                try {
                    val response = repo.getGenerateStatusQuestion(jobId)
                    if (response.isSuccessful) {
                        val body = response.body()
                        body?.let {
                            _status.postValue(it.status ?: "Unknown")
                            when (it.status) {
                                "finished" -> {
                                    getAllQuestions()
                                    return@launch
                                }
                                "failed" -> return@launch
                                else -> {
                                    android.util.Log.d("GenerateQuestionViewModel", "Status job lain: ${it.status}")
                                }
                            }
                        }
                    } else {
                        _status.postValue("error")
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    _status.postValue("error")
                }
                delay(2000)
            }
        }
    }

    fun getAllQuestions() {
        val classroomId = currentClassroomId
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = repo.getAllQuestion(classroomId)
                if (response.isSuccessful) {
                    response.body()?.let { list ->
                        _questions.value = list
                    }
                } else {
                    _error.value = "Gagal load dat: ${response.code()}"
                }
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteQuestion(questionId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = repo.deleteQuestions(questionId)
                if (response.isSuccessful) {
                    response.body()?.let {
                        _deleteResult.postValue(it)
                    }
                } else {
                    _error.value = "Gagal Menghapus Soal: ${response.code()}"
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

}