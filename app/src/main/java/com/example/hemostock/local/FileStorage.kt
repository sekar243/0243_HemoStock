package com.example.hemostock.local

import android.content.Context
import android.net.Uri
import java.io.File
import java.util.UUID

class FileStorage(context: Context) {
    private val appContext = context.applicationContext
    private val root: File get() = appContext.filesDir

    fun saveFromUri(uri: Uri): String? {
        return try {
            val dir = File(root, DIR).apply { mkdirs() }
            val name = "label_${UUID.randomUUID()}.jpg"
            val target = File(dir, name)
            val input = appContext.contentResolver.openInputStream(uri) ?: return null
            input.use { source -> target.outputStream().use { output -> source.copyTo(output) } }
            "$DIR/$name"
        } catch (e: Exception) {
            null
        }
    }

    fun resolve(relativePath: String?): File? {
        if (relativePath.isNullOrBlank()) return null
        val file = File(root, relativePath)
        val base = root.canonicalPath + File.separator
        return if (file.canonicalPath.startsWith(base)) file else null
    }

    fun exists(relativePath: String?): Boolean = resolve(relativePath)?.isFile == true

    fun delete(relativePath: String?) {
        resolve(relativePath)?.takeIf { it.isFile }?.delete()
    }

    private companion object {
        const val DIR = "labels"
    }
}