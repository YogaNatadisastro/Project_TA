package com.example.cat_apps_ta.di.api.apiCAT

import com.example.cat_apps_ta.di.model.module.ModuleListResponse
import com.example.cat_apps_ta.di.model.module.ModuleResourceResponse
import com.example.cat_apps_ta.di.model.upload.UploadResourceResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface ApiServiceCAT {

    @Multipart
    @POST("/upload_resource")
    suspend fun uploadResource(
        @Part("resource_name") resourceName: RequestBody,
        @Part file: MultipartBody.Part
    ): Response<UploadResourceResponse>

    @GET("/list-resources")
    suspend fun getAllResource(): Response<ModuleListResponse>

}