package com.example.panalsuite.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

/**
 * Saves the evidence photos (from the camera or the gallery) inside the app's private storage.
 * The photos stay on the phone; only their file path is saved with the ticket.
 */
class EvidenceStorage(context: Context) {

    private val appContext = context.applicationContext
    private val folder: File by lazy { File(appContext.filesDir, "evidence").apply { mkdirs() } }

    /** Photo taken with the camera (TakePicturePreview returns a Bitmap). */
    fun saveBitmap(bitmap: Bitmap): String {
        val file = newFile()
        FileOutputStream(file).use { output ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output)
        }
        return file.absolutePath
    }

    /** Photo chosen from the gallery: it is copied (and made smaller) so it keeps working later. */
    fun saveFromUri(uri: Uri): String? {
        val resolver = appContext.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sampleSize = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / sampleSize > MAX_SIDE_PX) {
            sampleSize *= 2
        }
        val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val bitmap = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
            ?: return null
        return saveBitmap(bitmap)
    }

    fun delete(path: String) {
        File(path).takeIf { it.parentFile == folder }?.delete()
    }

    private fun newFile(): File = File(folder, "evidence_${System.currentTimeMillis()}.jpg")

    private companion object {
        const val JPEG_QUALITY = 85
        const val MAX_SIDE_PX = 1600
    }
}
