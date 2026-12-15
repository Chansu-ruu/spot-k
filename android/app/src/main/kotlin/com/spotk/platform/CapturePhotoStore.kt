package com.spotk.platform

import android.content.Context
import androidx.core.net.toUri
import androidx.core.content.FileProvider
import com.barabara.core.application.CapturePhotoPort
import com.barabara.core.application.PreparedCapturePhoto
import java.io.File
import java.security.MessageDigest

class CapturePhotoStore(private val context: Context, private val db: LearningDatabase) : CapturePhotoPort {
    override fun prepare(sourceUri: String): PreparedCapturePhoto {
        val folder = File(context.filesDir, "captured_signs").apply { check(isDirectory || mkdirs()) }
        val temporary = File.createTempFile("preparing-", ".jpg", folder)
        try {
            val digest = MessageDigest.getInstance("SHA-256")
            context.contentResolver.openInputStream(sourceUri.toUri())?.use { input ->
                temporary.outputStream().use { output ->
                    val buffer = ByteArray(8192)
                    var count: Int
                    var size = 0L
                    while (input.read(buffer).also { count = it } != -1) {
                        size += count
                        require(size <= 20L * 1024 * 1024) { "Photo is too large." }
                        digest.update(buffer, 0, count)
                        output.write(buffer, 0, count)
                    }
                    require(size > 0) { "Photo is empty." }
                }
            } ?: error("Could not open photo.")
            val hash = digest.digest().joinToString("") { "%02x".format(it) }
            val final = File(folder, "capture-$hash.jpg")
            val created = !final.exists()
            if (created) check(temporary.renameTo(final)) { "Could not finish saving photo." }
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", final).toString()
            return PreparedCapturePhoto(uri, hash, created)
        } finally { temporary.delete() }
    }

    override fun discard(uri: String) {
        val parsed = uri.toUri()
        if (parsed.authority != "${context.packageName}.fileprovider" || parsed.pathSegments.firstOrNull() != "captured_signs") return
        if (db.learningDao().photoReferenceCount(uri) != 0) return
        val folder = File(context.filesDir, "captured_signs").canonicalFile
        val file = File(folder, parsed.lastPathSegment ?: return).canonicalFile
        if (file.parentFile == folder) file.delete()
    }
}
