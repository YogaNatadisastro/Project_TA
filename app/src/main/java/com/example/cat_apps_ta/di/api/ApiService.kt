package com.example.cat_apps_ta.di.api

import com.example.cat_apps_ta.di.model.login.LoginRequest
import com.example.cat_apps_ta.di.model.login.LoginResponse
import com.example.cat_apps_ta.di.model.sigunp.SignUpRequest
import com.example.cat_apps_ta.di.model.sigunp.SignUpResponse
import com.example.cat_apps_ta.di.model.student.classroom.Classroom
import com.example.cat_apps_ta.di.model.student.classroom.StudentClassroomResponse
import com.example.cat_apps_ta.di.model.student.classroom.crete.StudentClassroomCreateResponse
import com.example.cat_apps_ta.di.model.student.classroom.crete.StudentClassroomRequest
import com.example.cat_apps_ta.di.model.student.detail.ClassroomDetailResponse
import com.example.cat_apps_ta.di.model.subject.SubjectResponseItem
import com.example.cat_apps_ta.di.model.teacher.classroom.ClassroomResponse
import com.example.cat_apps_ta.di.model.teacher.classroom.create.ClassroomRequest
import com.example.cat_apps_ta.di.model.teacher.classroom.create.CreateClassroomResponse
import com.example.cat_apps_ta.di.model.teacher.classroom.get.ClassroomDetailResponseTeacher
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {

    @POST("api/auth/signup")
    suspend fun postRegister(@Body registerReq: SignUpRequest): SignUpResponse

    @POST("api/auth/login")
    suspend fun postLogin(@Body loginReq: LoginRequest): LoginResponse

    @GET("api/student/student-classroom")
    suspend fun getClassroomStudent(): Response<StudentClassroomResponse>

    @GET("api/student/student-classrooms/{user_id}/{classroom_id}")
    suspend fun getDetailClassroom(
        @Path("user_id") userId: Int,
        @Path("classroom_id") classroomId: Int
    ): Response<ClassroomDetailResponse>


    @GET("api/classrooms/classrooms/{id}")
    suspend fun getDetailClassroomTeacher(
        @Path("id") id: Int
    ): Response<ClassroomDetailResponseTeacher>

//    @GET("api/classrooms/classrooms/{classroom_id}")
//    suspend fun getDetailClassroomTeacher(
//        @Path("classroom_id") classroomId: Int
//    ): Response<>

    @GET("api/classrooms/classroom")
    suspend fun getClassroom(): Response<ClassroomResponse>

    @GET("api/subject/subjects")
    suspend fun getSubjects(): Response<List<SubjectResponseItem>>

    @POST("api/classrooms/classrooms")
    suspend fun createClassroom(
        @Body request: ClassroomRequest
    ) : Response<CreateClassroomResponse>

    @POST("api/student/student-classrooms")
    suspend fun createStudentClassroom(
        @Body request: StudentClassroomRequest
    ) : Response<StudentClassroomCreateResponse>
}