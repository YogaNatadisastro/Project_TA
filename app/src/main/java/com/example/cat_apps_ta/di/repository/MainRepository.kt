package com.example.cat_apps_ta.di.repository

import android.content.Context
import android.net.Uri
import com.example.cat_apps_ta.di.api.ApiClient
import com.example.cat_apps_ta.di.model.login.LoginRequest
import com.example.cat_apps_ta.di.model.module.ModuleListResponse
import com.example.cat_apps_ta.di.model.question.GenerateStatusResponse
import com.example.cat_apps_ta.di.model.question.JobIdGenerateQuestions
import com.example.cat_apps_ta.di.model.question.QuestionDeleteResponseItem
import com.example.cat_apps_ta.di.model.question.QuestionGeneratedRequest
import com.example.cat_apps_ta.di.model.question.QuestionListResponseItem
import com.example.cat_apps_ta.di.model.sigunp.SignUpRequest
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
import com.example.cat_apps_ta.utils.Resource
import com.example.cat_apps_ta.utils.UploadModuleHelper
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Call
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

    suspend fun getAllQuestion(classroomId: Int): Response<List<QuestionListResponseItem>> =
        ApiClient.apiService.getAllQuestions(classroomId)

    suspend fun deleteQuestions(questionId: Int): Response<QuestionDeleteResponseItem> =
        ApiClient.apiService.deleteQuestion(questionId)

    suspend fun createExam(request: ExamRequest): Response<ExamCreatedResponse> =
        ApiClient.apiService.createExam(request)

    suspend fun getExamList(classroomId: Int, userId: Int): Response<List<ExamListResponseItem>> =
        ApiClient.apiService.getExamList(classroomId, userId)

    suspend fun getResultExam(examId: Int, userId: Int, classroomId: Int): Response<ResultExamResponse> =
        ApiClient.apiService.getResultExam(examId, userId, classroomId)

    suspend fun getDetailResultExam(attemptId: Int): Response<ResultExamDetailResponse> =
        ApiClient.apiService.getDetailResult(attemptId)

    suspend fun getDetailExam(examId: Int): Response<ExamDetailResponse> =
        ApiClient.apiService.getExamDetail(examId)

    suspend fun submitExam(request: ExamSubmitRequest): Response<SubmitResponse> =
        ApiClient.apiService.submitExam(request)

    suspend fun getSubjects(): Response<List<SubjectResponseItem>> =
        ApiClient.apiService.getSubjects()

    suspend fun createStudentClassroom(request: StudentClassroomRequest): Response<StudentClassroomCreateResponse> =
        ApiClient.apiService.createStudentClassroom(request)

    suspend fun getAllModules(classroomId: Int): Response<ModuleListResponse> =
        ApiClient.apiService.getAllModules(classroomId)

    suspend fun generateQuestions(request: QuestionGeneratedRequest): Response<JobIdGenerateQuestions> =
        ApiClient.apiService.generateQuestions(request)

    suspend fun getGenerateStatusQuestion(jobId: String): Response<GenerateStatusResponse> =
        ApiClient.apiService.getGenerateStatus(jobId)

    suspend fun downloadModule(resourceName: String?): Response<ResponseBody> =
        ApiClient.apiService.downloadResource(resourceName)

    fun refreshToken(request: RefreshTokenRequest): Call<RefreshTokenResponse> =
        ApiClient.apiService.refreshToken(request)

    suspend fun uploadModule(
        context: Context,
        fileUri: Uri,
        resourceName: String,
        moduleName: String,
        classroomId: Int,
        onProgress: (Long, Long) -> Unit
        ): Response<ModuleResponse> {

        val (filePart, resourceBody, moduleBody, classroomBody) = UploadModuleHelper.createMultipartParts(
            context = context,
            fileUri = fileUri,
            resourceName = resourceName,
            moduleName = moduleName,
            classroomId = classroomId,
            onProgress = onProgress)

        return ApiClient.apiService.uploadModule(
            filePart,
            resourceBody,
            moduleBody,
            classroomBody
        )
    }

}