package com.example.sovenok.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max

object CustomImagesRepository {
    private const val PREFS = "mnemo_custom_images"
    private const val KEY = "overrides_json"
    private const val DIR = "mnemo_custom"
    private const val MAX_DIM = 1024

    fun dir(context: Context): File =
        File(context.filesDir, DIR).apply { if (!exists()) mkdirs() }

    fun getValue(context: Context, textId: String, lineIndex: Int): String? {
        val json = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY, null) ?: return null
        val obj = JSONObject(json).optJSONObject(textId) ?: return null
        return if (obj.has(lineIndex.toString())) obj.getString(lineIndex.toString()) else null
    }

    fun setValue(context: Context, textId: String, lineIndex: Int, value: String?) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val root = JSONObject(prefs.getString(KEY, "{}") ?: "{}")
        val obj = root.optJSONObject(textId) ?: JSONObject().also { root.put(textId, it) }
        if (value == null) obj.remove(lineIndex.toString()) else obj.put(lineIndex.toString(), value)
        if (obj.length() == 0) root.remove(textId)
        prefs.edit().putString(KEY, root.toString()).apply()
    }

    fun clearText(context: Context, textId: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val root = JSONObject(prefs.getString(KEY, "{}") ?: "{}")
        val obj = root.optJSONObject(textId) ?: return
        val keys = obj.keys().asSequence().toList()
        for (k in keys) {
            val v = obj.getString(k)
            if (v.isNotEmpty()) File(dir(context), v).delete()
        }
        root.remove(textId)
        prefs.edit().putString(KEY, root.toString()).apply()
    }

    fun hasAny(context: Context, textId: String): Boolean =
        getValue(context, textId, 0) != null ||
        getValue(context, textId, 1) != null ||
        getValue(context, textId, 2) != null ||
        getValue(context, textId, 3) != null ||
        getValue(context, textId, 4) != null ||
        getValue(context, textId, 5) != null ||
        getValue(context, textId, 6) != null ||
        getValue(context, textId, 7) != null ||
        getValue(context, textId, 8) != null

    fun importImage(context: Context, uri: Uri): String? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            val srcMax = max(bounds.outWidth, bounds.outHeight)
            if (srcMax <= 0) return null
            val opts = BitmapFactory.Options().apply {
                inSampleSize = calcSample(srcMax, MAX_DIM)
            }
            val bmp = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            } ?: return null
            val scaled = scaleToMax(bmp, MAX_DIM)
            val name = "img_${System.currentTimeMillis()}_${(1000..9999).random()}.jpg"
            FileOutputStream(File(dir(context), name)).use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 92, out)
            }
            if (scaled != bmp) bmp.recycle()
            scaled.recycle()
            name
        } catch (e: Exception) {
            null
        }
    }

    fun loadBitmap(context: Context, fileName: String): Bitmap? =
        BitmapFactory.decodeFile(File(dir(context), fileName).absolutePath)

    private fun calcSample(srcMax: Int, target: Int): Int {
        var s = 1
        while (srcMax / s > target) s *= 2
        return s
    }

    private fun scaleToMax(bmp: Bitmap, maxDim: Int): Bitmap {
        val m = max(bmp.width, bmp.height)
        if (m <= maxDim) return bmp
        val r = maxDim.toFloat() / m
        return Bitmap.createScaledBitmap(bmp, (bmp.width * r).toInt(), (bmp.height * r).toInt(), true)
    }
}
