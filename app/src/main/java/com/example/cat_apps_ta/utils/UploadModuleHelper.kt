package com.example.cat_apps_ta.utils

import android.annotation.SuppressLint
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.provider.OpenableColumns
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream

data class UploadParts(
    val filePart: MultipartBody.Part,
    val resourceBody: RequestBody,
    val moduleBody: RequestBody,
    val classroomBody: RequestBody
)

object UploadModuleHelper {

    @SuppressLint("Recycle")
    fun createMultipartParts (
        context: Context,
        fileUri: Uri,
        resourceName: String,
        moduleName: String,
        classroomId: Int,
        onProgress: (Long, Long) -> Unit
    ): UploadParts {

        val fileName = getFileName(context, fileUri) ?: "upload_file.pdf"
        val mimeType = context.contentResolver.getType(fileUri)
            ?: "application/octet-stream"

        val tempFile = File(context.cacheDir, fileName)
        context.contentResolver.openInputStream(fileUri)?.use { input ->
            FileOutputStream(tempFile).use { output ->
                input.copyTo(output)
            }
        }

        val requestBody = ProgressRequestBody(
            file = tempFile,
            contentType = mimeType.toMediaTypeOrNull(),
            onProgress = onProgress
        )

        //Multipart file part
        val filePart = MultipartBody.Part.createFormData(
            name = "file",
            filename = "module_file.pdf",
            body = requestBody
        )

        val resourceBody = resourceName.toRequestBody("text/plain".toMediaTypeOrNull())
        val moduleBody = moduleName.toRequestBody("text/plain".toMediaTypeOrNull())
        val classroomBody = classroomId.toString().toRequestBody("text/plain".toMediaTypeOrNull())

        return UploadParts(
            filePart,
            resourceBody,
            moduleBody,
            classroomBody
        )
    }

    private fun getFileName(context: Context, uri: Uri): String? {
        var name: String? = null
        val cursor: Cursor? = context.contentResolver.query(uri, null, null, null, null)

        cursor?.use {
            val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIndex != -1 && it.moveToFirst()) {
                name = it.getString(nameIndex)
            }
        }
        return name
    }
}