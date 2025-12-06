package com.example.cat_apps_ta.utils

import okhttp3.MediaType
import okhttp3.RequestBody
import okio.BufferedSink
import okio.source
import java.io.File
import kotlin.math.sin

class ProgressRequestBody(
    private val file: File,
    private val contentType: MediaType?,
    private val onProgress: (bytesWritten: Long, contentLength: Long) -> Unit
) : RequestBody() {

    override fun contentType(): MediaType? = contentType

    override fun contentLength(): Long = file.length()


    override fun writeTo(sink: BufferedSink) {
        val length = contentLength()
        val bufferSize = 8 * 1024L

        file.source().use { source ->
            var totalBytesRead = 0L
            var read: Long

            while (source.read(sink.buffer, bufferSize).also { read = it } != -1L) {
                totalBytesRead += read
                sink.flush()

                onProgress(totalBytesRead, length)
            }
        }
    }
}