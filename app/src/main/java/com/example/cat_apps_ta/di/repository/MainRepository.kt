package com.example.cat_apps_ta.di.repository

import com.example.cat_apps_ta.di.api.ApiClient
import com.example.cat_apps_ta.di.model.login.LoginRequest
import com.example.cat_apps_ta.di.model.sigunp.SignUpRequest
import com.example.cat_apps_ta.di.model.student.classroom.Classroom
import com.example.cat_apps_ta.di.model.student.classroom.StudentClassroomResponse
import com.example.cat_apps_ta.di.model.student.classroom.crete.StudentClassroomCreateResponse
import com.example.cat_apps_ta.di.model.student.classroom.crete.StudentClassroomRequest
import com.example.cat_apps_ta.di.model.student.detail.ClassroomDetailResponse
import com.example.cat_apps_ta.di.model.subject.SubjectResponseItem
import com.example.cat_apps_ta.di.model.teacher.classroom.ClassroomResponse
import com.example.cat_apps_ta.di.model.teacher.classroom.Subject
import com.example.cat_apps_ta.di.model.teacher.classroom.create.ClassroomRequest
import com.example.cat_apps_ta.di.model.teacher.classroom.create.CreateClassroomResponse
import com.example.cat_apps_ta.di.model.teacher.classroom.get.ClassroomDetailResponseTeacher
import retrofit2.Response

class MainRepository {
    suspend fun registerUser(request: SignUpRequest) =
        ApiClient.apiService.postRegister(request)

    suspend fun loginUser(request: LoginRequest) =
        ApiClient.apiService.postLogin(request)

    suspend fun getClassroomStudent(): Response<StudentClassroomResponse> =
        ApiClient.apiService.getClassroomStudent()

    suspend fun getDetailClassroom(userId: Int, classroomId: Int): Response<ClassroomDetailResponse> =
        ApiClient.apiService.getDetailClassroom(userId, classroomId)

    suspend fun getDetailClassroomTeacher(id: Int): Response<ClassroomDetailResponseTeacher> =
        ApiClient.apiService.getDetailClassroomTeacher(id)

    suspend fun getClassroomTeacher(): Response<ClassroomResponse> =
        ApiClient.apiService.getClassroom()

    suspend fun createClassroom(request: ClassroomRequest): Response<CreateClassroomResponse> =
        ApiClient.apiService.createClassroom(request)

    suspend fun getSubjects(): Response<List<SubjectResponseItem>> =
        ApiClient.apiService.getSubjects()

    suspend fun createStudentClassroom(request: StudentClassroomRequest): Response<StudentClassroomCreateResponse> =
        ApiClient.apiService.createStudentClassroom(request)
}