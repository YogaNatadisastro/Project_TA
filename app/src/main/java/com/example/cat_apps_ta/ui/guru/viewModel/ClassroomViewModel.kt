package com.example.cat_apps_ta.ui.guru.viewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cat_apps_ta.di.model.classroom.teacher.ClassroomResponse
import com.example.cat_apps_ta.di.model.classroom.teacher.ClassroomsItem
import com.example.cat_apps_ta.di.model.classroom.teacher.create.ClassroomRequest
import com.example.cat_apps_ta.di.model.classroom.teacher.create.CreateClassroomResponse
import com.example.cat_apps_ta.di.model.classroom.teacher.get.ClassroomDetailResponseTeacher
import com.example.cat_apps_ta.di.repository.MainRepository
import kotlinx.coroutines.launch
import retrofit2.Response

class ClassroomViewModel(private val repo: MainRepository) : ViewModel() {

    val teacherClassroomResponse = MutableLiveData<ClassroomResponse>()
    val teacherClassrooms = MutableLiveData<List<ClassroomsItem>>()

    private val _createClassroomTeacher = MutableLiveData<Response<CreateClassroomResponse>>()
    val createClassroomResponse: LiveData<Response<CreateClassroomResponse>> get() = _createClassroomTeacher

    val classroomDetailResponse = MutableLiveData<ClassroomDetailResponseTeacher>()

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> get() = _errorMessage

    fun getClassroomTeacher() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response : Response<ClassroomResponse> = repo.getClassroomTeacher()
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body() !!
                    teacherClassroomResponse.value = body
                    teacherClassrooms.value = body.classrooms?.filterNotNull()
                } else {
                    _errorMessage.value = response.message()
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message ?:  "unknown error"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun getClassroomDetailTeacher(id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response: Response<ClassroomDetailResponseTeacher> = repo.getDetailClassroomTeacher(id)
                if (response.isSuccessful && response.body() != null) {
                    classroomDetailResponse.value = response.body()
                } else {
                   _errorMessage.value = response.message()
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Unknown error"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun createClassroom(request: ClassroomRequest) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = repo.createClassroom(request)
                _createClassroomTeacher.value = response

                if (response.isSuccessful) {
                    getClassroomTeacher()
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }
}