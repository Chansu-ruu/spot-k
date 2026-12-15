package com.spotk.platform

import android.content.Context
import androidx.core.net.toUri
import com.barabara.core.application.ProfilePhotoPort
import java.io.File

class ProfilePhotoStore(private val context: Context) : ProfilePhotoPort {
    override fun importPhoto(sourceUri: String) = SignPhotoCropper(context, "profile_photos").crop(sourceUri, SignCrop(0f, 0f, 1f))
    override fun discardImportedPhoto(uri: String) {
        val parsed = uri.toUri()
        if (parsed.authority != "${context.packageName}.fileprovider" || parsed.pathSegments.firstOrNull() != "profile_photos") return
        val name = parsed.lastPathSegment ?: return
        val folder = File(context.filesDir, "profile_photos").canonicalFile
        val file = File(folder, name).canonicalFile
        if (file.parentFile == folder) file.delete()
    }
}
