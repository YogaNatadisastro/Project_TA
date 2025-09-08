package com.example.cat_apps_ta.ui.guru.viewModel

import android.content.ContentResolver
import android.content.Context
import android.content.res.Resources
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cat_apps_ta.di.api.apiCAT.ApiServiceCAT
import com.example.cat_apps_ta.di.model.module.ResourcesItem
import com.example.cat_apps_ta.di.model.upload.UploadResourceResponse
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody

class UploadModuleViewModel (private val apiServiceCAT: ApiServiceCAT) : ViewModel() {

    private val _uploadResult = MutableLiveData<Result<UploadResourceResponse>>()
    private val _resourceList = MutableLiveData<List<ResourcesItem>>()
    private val _error = MutableLiveData<String>()

    val error: LiveData<String> = _error
    val resourceList: LiveData<List<ResourcesItem>> = _resourceList
    val uploadResult: LiveData<Result<UploadResourceResponse>> = _uploadResult

    fun uploadResource(resourcesName: String, fileUrl: Uri, context: Context) {
        viewModelScope.launch {
            try {
                val resourceNameBody = RequestBody.create(
                    "text/plain".toMediaTypeOrNull(), resourcesName
                )

                val filePart = prepareFilePart("file", fileUrl, context)

                val response = apiServiceCAT.uploadResource(resourceNameBody, filePart)

                if (response.isSuccessful) {
                    response.body()?.let {
                        _uploadResult.value = Result.success(it)
                    } ?: run {
                        _uploadResult.value = Result.failure(Exception("Response body kosong"))
                    }
                } else {
                    _uploadResult.value = Result.failure(Exception("Upload gagal"))
                }
            } catch (e: Exception) {
                _uploadResult.value = Result.failure(e)
            }
        }
    }

    fun getModuleResource() {
        viewModelScope.launch {
            try {
                val response = apiServiceCAT.getAllResource()
                if (response.isSuccessful) {
                    val body = response.body()
                    val resources = body?.resources?.filterNotNull() ?: emptyList()
                    _resourceList.value = resources
                } else {
                    _error.value = "Gagal ambil file"
                }
            } catch (e: Exception) {
                _error.value = "Terjadi error"
            }
        }
    }

    private fun prepareFilePart(partName: String, fileUri: Uri, context: Context): MultipartBody.Part {
        val contentResolver = context.contentResolver
        val inputStream = contentResolver.openInputStream(fileUri)
            ?: throw Exception("Gagal buka file")
        val fileBytes = inputStream.readBytes()

        val requestFile = RequestBody.create(
            "application/pdf".toMediaTypeOrNull(), fileBytes
        )

        val fileName = getFileNameFromUri(fileUri, contentResolver) ?: "uploaded_file.pdf"

        return MultipartBody.Part.createFormData(partName, fileName, requestFile)
    }

    private fun getFileNameFromUri(uri: Uri, contentResolver: ContentResolver): String? {
        var name: String? = null
        val cursor = contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (it.moveToFirst() && nameIndex != -1) {
                name = it.getString(nameIndex)
            }
        }
        return name
    }

}