package com.aura.stylist

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import android.webkit.JavascriptInterface
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

/**
 * JavaScript interface to enable communication between web app and native Android
 */
class AndroidJavaScriptInterface(
    private val context: Context,
    private val permissionManager: PermissionManager
) {

    /**
     * Get the native app version
     */
    @JavascriptInterface
    fun getNativeVersion(): String {
        return try {
            val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            packageInfo.versionName ?: "1.0.0"
        } catch (e: Exception) {
            "1.0.0"
        }
    }

    /**
     * Get the native app version code
     */
    @JavascriptInterface
    fun getVersionCode(): Int {
        return try {
            val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                packageInfo.longVersionCode.toInt()
            } else {
                @Suppress("DEPRECATION")
                packageInfo.versionCode
            }
        } catch (e: Exception) {
            1
        }
    }

    /**
     * Check if running in WebView
     */
    @JavascriptInterface
    fun isWebView(): Boolean {
        return true
    }

    /**
     * Get platform name
     */
    @JavascriptInterface
    fun getPlatform(): String {
        return "android"
    }

    /**
     * Share content using native share sheet
     */
    @JavascriptInterface
    fun shareContent(text: String, url: String = "") {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val shareIntent = Intent().apply {
                    action = Intent.ACTION_SEND
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, if (url.isNotEmpty()) "$text\n$url" else text)
                }

                val chooserIntent = Intent.createChooser(shareIntent, "Share via")
                chooserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(chooserIntent)
            } catch (e: Exception) {
                showToast("Failed to share content")
            }
        }
    }

    /**
     * Save base64 image to gallery
     */
    @JavascriptInterface
    fun saveToGallery(base64Image: String, fileName: String = "aura_stylist_${System.currentTimeMillis()}.jpg") {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Remove data URL prefix if present
                val base64Data = base64Image.substringAfter("base64,")

                // Decode base64 to bitmap
                val imageBytes = Base64.decode(base64Data, Base64.DEFAULT)
                val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)

                // Save to gallery
                val saved = saveBitmapToGallery(bitmap, fileName)

                withContext(Dispatchers.Main) {
                    if (saved) {
                        showToast("Image saved to gallery")
                    } else {
                        showToast("Failed to save image")
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    showToast("Error saving image: ${e.message}")
                }
            }
        }
    }

    /**
     * Save bitmap to gallery
     */
    private fun saveBitmapToGallery(bitmap: Bitmap, fileName: String): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                // Use MediaStore for Android 10+
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Aura Stylist")
                }

                val uri = context.contentResolver.insert(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    contentValues
                )

                uri?.let {
                    context.contentResolver.openOutputStream(it)?.use { outputStream ->
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 95, outputStream)
                    }
                    true
                } ?: false
            } else {
                // Legacy method for Android 9 and below
                @Suppress("DEPRECATION")
                MediaStore.Images.Media.insertImage(
                    context.contentResolver,
                    bitmap,
                    fileName,
                    "Outfit image from Aura Stylist"
                )
                true
            }
        } catch (e: IOException) {
            false
        }
    }

    /**
     * Check if a specific permission is granted
     */
    @JavascriptInterface
    fun checkPermission(permissionType: String): Boolean {
        return when (permissionType.lowercase()) {
            "camera" -> permissionManager.arePermissionsGranted(PermissionManager.CAMERA_PERMISSIONS)
            "microphone", "audio" -> permissionManager.arePermissionsGranted(PermissionManager.MICROPHONE_PERMISSIONS)
            "location" -> permissionManager.arePermissionsGranted(PermissionManager.LOCATION_PERMISSIONS)
            "storage" -> permissionManager.arePermissionsGranted(PermissionManager.STORAGE_PERMISSIONS)
            else -> false
        }
    }

    /**
     * Request a specific permission
     * Note: This will trigger the permission request flow
     */
    @JavascriptInterface
    fun requestPermission(permissionType: String) {
        CoroutineScope(Dispatchers.Main).launch {
            when (permissionType.lowercase()) {
                "camera" -> permissionManager.requestCameraPermission()
                "microphone", "audio" -> permissionManager.requestMicrophonePermission()
                "location" -> permissionManager.requestLocationPermission()
                "storage" -> permissionManager.requestStoragePermission()
            }
        }
    }

    /**
     * Show a toast message
     */
    @JavascriptInterface
    fun showToast(message: String) {
        CoroutineScope(Dispatchers.Main).launch {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Log message (for debugging)
     */
    @JavascriptInterface
    fun log(message: String) {
        android.util.Log.d("WebView", message)
    }

    /**
     * Get device info
     */
    @JavascriptInterface
    fun getDeviceInfo(): String {
        return """
            {
                "platform": "android",
                "osVersion": "${Build.VERSION.RELEASE}",
                "apiLevel": ${Build.VERSION.SDK_INT},
                "manufacturer": "${Build.MANUFACTURER}",
                "model": "${Build.MODEL}",
                "appVersion": "${getNativeVersion()}"
            }
        """.trimIndent()
    }
}
