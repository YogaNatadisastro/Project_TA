package com.example.cat_apps_ta.ui.guru.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cat_apps_ta.di.model.teacher.classroom.ClassroomResponse
import com.example.cat_apps_ta.di.model.teacher.classroom.ClassroomsItem
import com.example.cat_apps_ta.di.model.teacher.classroom.create.ClassroomRequest
import com.example.cat_apps_ta.di.model.teacher.classroom.create.CreateClassroomResponse
import com.example.cat_apps_ta.di.model.teacher.classroom.get.ClassroomDetailResponseTeacher
import com.example.cat_apps_ta.di.repository.MainRepository
import kotlinx.coroutines.launch
import retrofit2.Response

class ClassroomViewModel : ViewModel() {

    private val repo = MainRepository()

    val teacherClassroomResponse = MutableLiveData<ClassroomResponse>()
    val teacherClassrooms = MutableLiveData<List<ClassroomsItem>>()
    val createClassroomResponse = MutableLiveData<CreateClassroomResponse>()
    val classroomDetailResponse = MutableLiveData<ClassroomDetailResponseTeacher>()
    val isLoading = MutableLiveData<Boolean>()
    val errorMessage = MutableLiveData<String>()

    fun getClassroomTeacher() {
        viewModelScope.launch {
            isLoading.value = true
            try {
                val response : Response<ClassroomResponse> = repo.getClassroomTeacher()
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body() !!
                    teacherClassroomResponse.value = body
                    teacherClassrooms.value = body.classrooms?.filterNotNull()
                } else {
                    errorMessage.value = response.message()
                }
            } catch (e: Exception) {
                errorMessage.value = e.message ?:  "unknown error"
            } finally {
                isLoading.value = false
            }
        }
    }

    fun getClassroomDetailTeacher(id: Int) {
        viewModelScope.launch {
            isLoading.value = true
            try {
                val response: Response<ClassroomDetailResponseTeacher> = repo.getDetailClassroomTeacher(id)
                if (response.isSuccessful && response.body() != null) {
                    classroomDetailResponse.value = response.body()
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

    fun createClassroom(
        className: String,
        description: String,
        enrollKey: String,
        userId: Int,
        subjectId: Int
    ) {
        viewModelScope.launch {
            isLoading.value = true
            runCatching {
                val request = ClassroomRequest(
                    className = className,
                    description = description,
                    enrollKey = enrollKey,
                    userId = userId,
                    subjectId = subjectId
                )
                repo.createClassroom(request)
            }.onSuccess { response ->
                if (response.isSuccessful && response.body() != null) {
                    createClassroomResponse.value = response.body()
                    getClassroomTeacher()
                } else {
                    errorMessage.value = response.message()
                }
            }.onFailure { throwable ->
                errorMessage.value = throwable.message ?: "Unknown error"
            }
            isLoading.value = false
        }
    }
}