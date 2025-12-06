package com.example.cat_apps_ta.di.api

import com.example.cat_apps_ta.di.model.classroom.Classroom
import com.example.cat_apps_ta.di.model.login.LoginRequest
import com.example.cat_apps_ta.di.model.login.LoginResponse
import com.example.cat_apps_ta.di.model.module.ModuleListResponse
import com.example.cat_apps_ta.di.model.question.GenerateStatusResponse
import com.example.cat_apps_ta.di.model.question.JobIdGenerateQuestions
import com.example.cat_apps_ta.di.model.question.QuestionDeleteResponseItem
import com.example.cat_apps_ta.di.model.question.QuestionGeneratedRequest
import com.example.cat_apps_ta.di.model.question.QuestionListResponseItem
import com.example.cat_apps_ta.di.model.sigunp.SignUpRequest
import com.example.cat_apps_ta.di.model.sigunp.SignUpResponse
import com.example.cat_apps_ta.di.model.classroom.StudentClassroomResponse
import com.example.cat_apps_ta.di.model.classroom.crete.StudentClassroomCreateResponse
import com.example.cat_apps_ta.di.model.classroom.crete.StudentClassroomRequest
import com.example.cat_apps_ta.di.model.classroom.detail.ClassroomDetailResponse
import com.example.cat_apps_ta.di.model.subject.SubjectResponseItem
import com.example.cat_apps_ta.di.model.classroom.teacher.ClassroomResponse
import com.example.cat_apps_ta.di.model.classroom.teacher.create.ClassroomRequest
import com.example.cat_apps_ta.di.model.classroom.teacher.create.CreateClassroomResponse
import com.example.cat_apps_ta.di.model.classroom.teacher.get.ClassroomDetailResponseTeacher
import com.example.cat_apps_ta.di.model.exam.ExamCreatedResponse
import com.example.cat_apps_ta.di.model.exam.ExamDetailResponse
import com.example.cat_apps_ta.di.model.exam.ExamListResponseItem
import com.example.cat_apps_ta.di.model.exam.ExamRequest
import com.example.cat_apps_ta.di.model.exam.ExamSubmitRequest
import com.example.cat_apps_ta.di.model.exam.SubmitResponse
import com.example.cat_apps_ta.di.model.module.ModuleResponse
import com.example.cat_apps_ta.di.model.result.ResultExamDetailResponse
import com.example.cat_apps_ta.di.model.result.ResultExamResponse
import com.example.cat_apps_ta.di.model.token.RefreshTokenRequest
import com.example.cat_apps_ta.di.model.token.RefreshTokenResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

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

    @GET("api/classrooms/classroom")
    suspend fun getClassroom(): Response<ClassroomResponse>

    @GET("api/subject/subjects")
    suspend fun getSubjects(): Response<List<SubjectResponseItem>>

    @GET("api/questions/all")
    suspend fun getAllQuestions(
        @Query("classroom_id") classroomId: Int
    ): Response<List<QuestionListResponseItem>>

    @POST("api/classrooms/classrooms")
    suspend fun createClassroom(
        @Body request: ClassroomRequest
    ) : Response<CreateClassroomResponse>

    @POST("api/exams/create")
    suspend fun createExam(
        @Body request: ExamRequest
    ) : Response<ExamCreatedResponse>

    @GET("api/exams/all")
    suspend fun getExamList(
        @Query("classroom_id") classroomId: Int,
        @Query("user_id") userId: Int
    ): Response<List<ExamListResponseItem>>

    @GET("api/exams/{exam_id}")
    suspend fun getExamDetail(
        @Path("exam_id") examId: Int
    ): Response<ExamDetailResponse>

    @POST("api/exams/answer/submit")
    suspend fun submitExam(
        @Body request: ExamSubmitRequest
    ) : Response<SubmitResponse>

    @GET("api/exams/attempts")
    suspend fun getResultExam(
        @Query("exam_id") examId: Int,
        @Query("user_id") userId: Int,
        @Query("classroom_id") classroomId: Int
    ): Response<ResultExamResponse>

    @GET("api/exams/attempts/{attempt_id}")
    suspend fun getDetailResult(
        @Path("attempt_id") attemptId: Int
    ): Response<ResultExamDetailResponse>

    @POST("api/questions/generate_question")
    suspend fun generateQuestions(
        @Body request: QuestionGeneratedRequest
    ): Response<JobIdGenerateQuestions>

    @GET("api/questions/generate_question/status/{job_id}")
    suspend fun getGenerateStatus(
        @Path("job_id") jobId: String
    ): Response<GenerateStatusResponse>

    @DELETE("api/questions/delete")
    suspend fun deleteQuestion(
        @Query("question_id") questionId: Int
    ): Response<QuestionDeleteResponseItem>

    @POST("api/student/student-classrooms")
    suspend fun createStudentClassroom(
        @Body request: StudentClassroomRequest
    ) : Response<StudentClassroomCreateResponse>

    @Multipart
    @POST("api/modules/upload")
    suspend fun uploadModule(
        @Part file: MultipartBody.Part,
        @Part("resource_name") resourceName: RequestBody,
        @Part("module_name") moduleName: RequestBody,
        @Part("classroom_id") classroomId: RequestBody
    ) : Response<ModuleResponse>

    @GET("api/modules/{classroom_id}")
    suspend fun getAllModules(
        @Path("classroom_id") classroomId: Int
    ): Response<ModuleListResponse>

    @GET("api/modules/resource/download/{resource_name}")
    suspend fun downloadResource(
        @Path("resource_name") resourceName: String?
    ): Response<ResponseBody>

    @POST("api/token/refresh")
    fun refreshToken(@Body body: RefreshTokenRequest): Call<RefreshTokenResponse>

}