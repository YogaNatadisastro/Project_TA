package com.example.cat_apps_ta.ui.studentPage.viewModel

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cat_apps_ta.di.model.student.classroom.Classroom
import com.example.cat_apps_ta.di.model.student.classroom.StudentClassroomResponse
import com.example.cat_apps_ta.di.model.student.classroom.StudentClassroomsItem
import com.example.cat_apps_ta.di.model.student.classroom.crete.StudentClassroomCreateResponse
import com.example.cat_apps_ta.di.model.student.classroom.crete.StudentClassroomRequest
import com.example.cat_apps_ta.di.model.student.detail.ClassroomDetail
import com.example.cat_apps_ta.di.model.student.detail.ClassroomDetailResponse
import com.example.cat_apps_ta.di.repository.MainRepository
import kotlinx.coroutines.launch
import retrofit2.Response

class StudentClassroomViewModel : ViewModel() {

    private val repository = MainRepository()

    val classroomResponse = MutableLiveData<StudentClassroomResponse>()
    val studentClassrooms = MutableLiveData<List<StudentClassroomsItem>>()

    val joinClassroom = MutableLiveData<StudentClassroomRequest>()
    val joinResponse = MutableLiveData<StudentClassroomCreateResponse>()

    val isLoading = MutableLiveData<Boolean>()
    val errorMessage = MutableLiveData<String?>()

    val detailClassroom = MutableLiveData<ClassroomDetail>()

    fun getClassroom() {
        viewModelScope.launch {
            isLoading.value = true
            try {
                val response : Response<StudentClassroomResponse> = repository.getClassroomStudent()
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body() !!
                    classroomResponse.value = body
                    studentClassrooms.value = body.studentClassrooms?.filterNotNull()
                } else {
                    errorMessage.value = response.message()
                }
            } catch (e: Exception) {
                errorMessage.value = e.message ?: "unknown error"
            } finally {
                isLoading.value = false
            }
        }
    }

    fun getDetailClassroom(userId: Int, classroomId: Int) {
        viewModelScope.launch {
            isLoading.value = true
            try {
                val response: Response<ClassroomDetailResponse> = repository.getDetailClassroom(userId, classroomId)
                if (response.isSuccessful && response.body() != null) {
                    val classroom = response.body()?.classroom
                    if (classroom != null) {
                        Log.d("DEBUG_CLASSROOM", "className: ${classroom.className}, description: ${classroom.description}")
                        detailClassroom.value = classroom
                        errorMessage.value = null
                    }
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

    fun joinClassroom(userId: Int, enrollKey: String) {
        val request = StudentClassroomRequest(userId = userId, enrollKey = enrollKey)
        joinClassroom.value = request

        viewModelScope.launch {
            isLoading.value = true
            try {
                val response = repository.createStudentClassroom(request)
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    joinResponse.value = body
                    errorMessage.value = null
                    getClassroom()
                } else {
                    errorMessage.value = "Join failed"
                }
            } catch (e: Exception) {
                errorMessage.value = e.message ?: "Unknown error"
            } finally {
                isLoading.value = false
            }
        }
    }

}