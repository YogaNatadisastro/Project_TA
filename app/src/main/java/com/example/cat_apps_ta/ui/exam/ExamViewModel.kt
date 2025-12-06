package com.example.cat_apps_ta.ui.exam

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cat_apps_ta.di.model.exam.AnswersItem
import com.example.cat_apps_ta.di.model.exam.ExamCreatedResponse
import com.example.cat_apps_ta.di.model.exam.ExamDetailResponse
import com.example.cat_apps_ta.di.model.exam.ExamListResponseItem
import com.example.cat_apps_ta.di.model.exam.ExamRequest
import com.example.cat_apps_ta.di.model.exam.ExamSubmitRequest
import com.example.cat_apps_ta.di.model.exam.SubmitResponse
import com.example.cat_apps_ta.di.model.result.DataItem
import com.example.cat_apps_ta.di.model.result.ResultExamDetailResponse
import com.example.cat_apps_ta.di.model.result.ResultExamResponse
import com.example.cat_apps_ta.di.repository.MainRepository
import kotlinx.coroutines.launch
import retrofit2.Response

class ExamViewModel(private val repository: MainRepository) : ViewModel() {

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _createExamResult = MutableLiveData<Response<ExamCreatedResponse>>()
    val createExamResult: LiveData<Response<ExamCreatedResponse>> get() = _createExamResult

    private val _submitResponse = MutableLiveData<SubmitResponse?>()
    val submitResponse: LiveData<SubmitResponse?> get() = _submitResponse

    private val _resultExamList = MutableLiveData<List<DataItem>>()
    val resultExamList: LiveData<List<DataItem>> get() = _resultExamList

    private val _resultDetailExam = MutableLiveData<ResultExamDetailResponse?>()
    val resultDetailExam: LiveData<ResultExamDetailResponse?> get() = _resultDetailExam

    private val _examList = MutableLiveData<List<ExamListResponseItem>>()
    val examList: LiveData<List<ExamListResponseItem>> get() = _examList

    private val _examDetail = MutableLiveData<ExamDetailResponse?>()
    val examDetail: LiveData<ExamDetailResponse?> get() = _examDetail

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> get() = _errorMessage

    fun createExam(request: ExamRequest) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = repository.createExam(request)
                _createExamResult.value = response
            } catch (e: Exception) {
                _errorMessage.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun submitExam(examId: Int, userId: Int, answers: List<AnswersItem>) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val request = ExamSubmitRequest(
                    examId = examId,
                    userId = userId,
                    answers = answers
                )

                val response = repository.submitExam(request)
                if (response.isSuccessful && response.body() != null) {
                    _submitResponse.value = response.body()
                } else {
                    _errorMessage.value = "Submit gagal: ${response.code()} - ${response.message()}"
                    _submitResponse.value = null
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Terjadi kesalahan saat submit jawaban"
                _submitResponse.value = null
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun getExamList(classroomId: Int, userId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = repository.getExamList(classroomId, userId)
                if (response.isSuccessful) {
                    _examList.value = response.body() ?: emptyList()
                } else {
                    _errorMessage.value = "Error: ${response.code()} - ${response.message()}"
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun getExamDetail(examId: Int) {
        viewModelScope.launch {
            try {
                val response = repository.getDetailExam(examId)
                if (response.isSuccessful) {
                    _examDetail.postValue(response.body())
                } else {
                    _examDetail.postValue(null)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _examDetail.postValue(null)
            }
        }
    }

    fun getResultExamDetail(attemptId: Int) {
        viewModelScope.launch {
            try {
                val response = repository.getDetailResultExam(attemptId)
                if (response.isSuccessful) {
                    _resultDetailExam.postValue(response.body())
                } else {
                    _resultDetailExam.postValue(null)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _resultDetailExam.postValue(null)
            }
        }
    }

    fun getResultExamList(examId: Int, classroomId: Int, userId: Int) {
        viewModelScope.launch {
            _isLoading.postValue(true)
            _errorMessage.postValue(null)
            try {
                val response: Response<ResultExamResponse> =
                    repository.getResultExam(examId, userId, classroomId)
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null && body.success == true) {
                        val dataList = body.data?.filterNotNull() ?: emptyList()
                        _resultExamList.postValue(dataList)
                        if (dataList.isEmpty()) {
                            _errorMessage.postValue("Tidak ada hasil ujian")
                        }
                    } else {
                        _resultExamList.postValue(emptyList())
                        val msg = body?.message ?: "Gagal Menampilkan Hasil Ujian"
                        _errorMessage.postValue(msg)
                        Log.w("ExamViewModel", "getResultExamList failed: $msg")
                    }
                } else {
                    _resultExamList.postValue(emptyList())
                    _errorMessage.postValue("Network error: ${response.code()} ${response.message()}")
                }
            } catch (e: Exception) {
                Log.e("ExamViewModel", "Exception while getResultExamList", e)
                _resultExamList.postValue(emptyList())
                _errorMessage.postValue(e.message ?: "Exception saat memuat data")
            } finally {
                _isLoading.postValue(false)
            }
        }
    }
}