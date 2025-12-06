package com.example.cat_apps_ta.ui.module

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cat_apps_ta.di.model.module.ModuleResponse
import com.example.cat_apps_ta.di.model.module.ModulesItem
import com.example.cat_apps_ta.di.repository.MainRepository
import com.example.cat_apps_ta.utils.CombinedLoadingLiveData
import com.example.cat_apps_ta.utils.helper.Helper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import java.io.File
import java.io.FileOutputStream

class UploadModuleViewModel (private val repo: MainRepository) : ViewModel() {
    //Helper
    private val helper = Helper

    private val _uploadResult = MutableLiveData<Result<ModuleResponse>>()
    private val _resourceList = MutableLiveData<List<ModulesItem>>()
    private val _error = MutableLiveData<String>()
    private val _downloadStatus = MutableLiveData<String>()
    private val _fileUri = MutableLiveData<Uri?>()
    private val _classroomId = MutableLiveData<Int?>()

    // Two Clear Flags
    private val _isUploading = MutableLiveData(false)
    private val _isFetching = MutableLiveData(false)
    private val _uploadingProgress = MutableLiveData(0)

    val isUploading: LiveData<Boolean> = _isUploading
    val isFetching: LiveData<Boolean> = _isFetching
    val isLoading = CombinedLoadingLiveData(_isUploading, _isFetching)

    val uploadProgress: LiveData<Int> = _uploadingProgress
    val error: LiveData<String> = _error
    val resourceList: LiveData<List<ModulesItem>> = _resourceList
    val uploadResult: LiveData<Result<ModuleResponse>> = _uploadResult
    val downloadStatus: LiveData<String> = _downloadStatus
    val fileUri: LiveData<Uri?> = _fileUri
    val classroomId: Int get() = _classroomId.value ?: -1

    fun setFileUri(uri: Uri?) {
        _fileUri.value = uri
    }

    fun setClassroomId(id: Int) {
        _classroomId.value = id
        Log.d("UploadVM", "setClassroomId: $id")
    }

    fun uploadResource(context: Context, resourceName: String, moduleName: String) {
        // Validate before set loading
        if (resourceName.isBlank()) {
            _error.value = "Resource name cannot be empty"
            return
        }
        if (classroomId <= 0) {
            _error.value = "Classroom Id invalid"
            return
        }
        if (_isUploading.value == true) return

        viewModelScope.launch {
            _isUploading.value = true
            _uploadingProgress.value = 0

            try {
                val response = withContext(Dispatchers.IO) {
                    repo.uploadModule(
                        context = context,
                        fileUri = fileUri.value!!,
                        resourceName = resourceName,
                        moduleName = moduleName,
                        classroomId = classroomId,
                        onProgress = { written, total ->
                            val percent = (written * 100 / total).toInt()
                            _uploadingProgress.postValue(percent)
                        }
                    )
                }
                if (response.isSuccessful) {
                    val body = response.body() ?: throw Exception("Empty response body")
                    _uploadResult.value = Result.success(body)

                    val currentList = _resourceList.value?.toMutableList() ?: mutableListOf()
                    currentList.add(ModulesItem(resourceName = resourceName))
                    _resourceList.value = currentList.toList()

                    pollModuleUntilAvailable(resourceName)
                } else {
                    val msg = helper.safeReadErrorBody(response.errorBody())
                    _uploadResult.value = Result.failure(Exception("Upload gagal: $msg"))
                    _error.value = "Upload gagal: $msg"
                }
            } catch (e: Exception) {
                _uploadResult.value = Result.failure(e)
                _error.value = "Upload error: ${e.message}"
            } finally {
                _isUploading.value = false
                _uploadingProgress.value = 0
            }
        }
    }

    fun getModuleResource(force: Boolean = false) {
        if (classroomId <= 0) {
            _error.value = "Classroom Id tidak valid"
            return
        }

        viewModelScope.launch {
            _isFetching.value = true
            try {
                Log.d("UploadModuleVM", "Fetching modules for classroomId=$classroomId")
                val response = repo.getAllModules(classroomId)
                Log.d("UploadModuleVM", "Response success=${response.isSuccessful}, body=${response.body()}")
                if (response.isSuccessful) {
                    _resourceList.value = response.body()?.modules ?: emptyList()
                } else {
                    _error.value = "Gagal ambil module: ${response.code()}"
                }
            } finally {
                _isFetching.value = false
            }
        }
    }

    fun downloadResource(resourcesName: String?, context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _downloadStatus.postValue("Downloading..")
                val response = repo.downloadModule(resourcesName)
                if (!response.isSuccessful) {
                    _downloadStatus.postValue("Failed: ${response.code()}")
                    return@launch
                }
                val body = response.body()
                if (body == null) {
                    _downloadStatus.postValue("Empty response body")
                    return@launch
                }
                val file = File(context.getExternalFilesDir(null), "$resourcesName.pdf")
                body.byteStream().use { input ->
                    FileOutputStream(file).use { output ->
                        input.copyTo(output)
                    }
                }
                Log.d("UploadModuleVM", "File tersimpan di: ${file.absoluteFile}")
                _fileUri.postValue(Uri.fromFile(file))
                _downloadStatus.postValue("Success")
            } catch (e: Exception) {
                Log.e("UploadModule", "Download error: ${e.message}")
                _downloadStatus.postValue("Error: ${e.message}")
            }
        }
    }

    private fun prepareFilePart(partName: String, fileUri: Uri, context: Context): MultipartBody.Part {
        val contentResolver = context.contentResolver
        val inputStream = contentResolver.openInputStream(fileUri)
            ?: throw Exception("Gagal buka file")
        val fileBytes = inputStream.readBytes()

        val requestFile = RequestBody.Companion.create(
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

    private fun pollModuleUntilAvailable(resourceName: String) {
        viewModelScope.launch {
            val startTime = System.currentTimeMillis()
            val timeout = 30_000L
            var found = false

            while (!found && System.currentTimeMillis() - startTime < timeout) {
                try {
                    val response = withContext(Dispatchers.IO) { repo.getAllModules(classroomId) }
                    if (response.isSuccessful) {
                        val list = response.body()?.modules?.filterNotNull() ?: emptyList()
                        _resourceList.value = list.map { it.copy() }
                        found = list.any { it.resourceName == resourceName }
                    }
                } catch (e: Exception) {
                    Log.e("UploadModuleVM", "Polling error: ${e.message}")
                }
                delay(1000)
            }
        }
    }

}