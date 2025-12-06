package com.example.cat_apps_ta.utils

import android.app.DownloadManager
import android.content.ActivityNotFoundException
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Environment
import android.util.Log
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import java.lang.Exception


object DownloadHelper {

    private const val BASE_MODULE_URL = "https://aqg-v3.quizify.my.id"

    private fun normalizeUrl(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.startsWith("http://", true) || trimmed.startsWith("https://", true)) {
            return trimmed
        }
        return "${BASE_MODULE_URL.trimEnd('/')}/${trimmed.trimStart()}"
    }

    fun downloadAndOpenPdf(context: Context, fileUrl: String, fileName: String) {
        try {
            val normalized = normalizeUrl(fileUrl)
            Log.e("DownloadHelper", "Normalized URL: $normalized")

            val uri = normalized.toUri()
            val scheme = uri.scheme?.lowercase()
            if (scheme != "http" && scheme != "https") {
                Toast.makeText(context, "Url tidak valid untuk diunduh: $normalized", Toast.LENGTH_SHORT).show()
                return
            }

            val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val request = DownloadManager.Request(uri)
                .setTitle(fileName)
                .setDescription("Downloading PDF...")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(true)

            val downloadId = downloadManager.enqueue(request)

            val onDownloadComplete = object : BroadcastReceiver() {
                override fun onReceive(context: Context?, intent: Intent?) {
                    val id = intent?.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L)
                    if (id != downloadId) return

                    try {
                        context?.unregisterReceiver(this)
                    } catch (_: IllegalArgumentException) {
                    }

                    val cursor = downloadManager.query(DownloadManager.Query().setFilterById(downloadId))
                    if (!cursor.moveToFirst()) {
                        cursor.close()
                        Toast.makeText(context, "Gagal membaca status download", Toast.LENGTH_SHORT).show()
                        return
                    }

                    val status = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
                    val uriString = cursor.getString(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_LOCAL_URI))
                    cursor.close()

                    when (status) {
                        DownloadManager.STATUS_SUCCESSFUL -> {
                            val fileUri = uriString.toUri()
                            Toast.makeText(context, "Download selesai", Toast.LENGTH_SHORT).show()
                            openPdf(context!!, fileUri)
                        }
                        DownloadManager.STATUS_FAILED -> {
                            Toast.makeText(context, "Download gagal", Toast.LENGTH_SHORT).show()
                            return
                        }
                        else -> {
                            Toast.makeText(context, "Status tidak diketahui", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
            ContextCompat.registerReceiver(
                context,
                onDownloadComplete,
                IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE),
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    fun openPdf(context: Context, fileUri: Uri) {
        val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
            setDataAndType(fileUri, "application/pdf")
            addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        try {
            context.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, "Tidak ada aplikasi untuk membukan PDF", Toast.LENGTH_SHORT).show()
        }
    }
}