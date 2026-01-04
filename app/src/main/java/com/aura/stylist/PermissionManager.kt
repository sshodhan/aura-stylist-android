package com.aura.stylist

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

/**
 * Manages runtime permissions for the application
 */
class PermissionManager(private val activity: Activity) {

    companion object {
        // Permission request codes
        const val REQUEST_CAMERA_PERMISSION = 1001
        const val REQUEST_MICROPHONE_PERMISSION = 1002
        const val REQUEST_LOCATION_PERMISSION = 1003
        const val REQUEST_STORAGE_PERMISSION = 1004
        const val REQUEST_ALL_PERMISSIONS = 1000

        // Permission arrays
        val CAMERA_PERMISSIONS = arrayOf(Manifest.permission.CAMERA)

        val MICROPHONE_PERMISSIONS = arrayOf(Manifest.permission.RECORD_AUDIO)

        val LOCATION_PERMISSIONS = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        val STORAGE_PERMISSIONS = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VIDEO
            )
        } else {
            arrayOf(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            )
        }

        val ALL_PERMISSIONS = CAMERA_PERMISSIONS + MICROPHONE_PERMISSIONS +
                             LOCATION_PERMISSIONS + STORAGE_PERMISSIONS
    }

    /**
     * Check if a specific permission is granted
     */
    fun isPermissionGranted(permission: String): Boolean {
        return ContextCompat.checkSelfPermission(
            activity,
            permission
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Check if all permissions in an array are granted
     */
    fun arePermissionsGranted(permissions: Array<String>): Boolean {
        return permissions.all { isPermissionGranted(it) }
    }

    /**
     * Request camera permission
     */
    fun requestCameraPermission() {
        if (!arePermissionsGranted(CAMERA_PERMISSIONS)) {
            if (shouldShowRationale(CAMERA_PERMISSIONS)) {
                showPermissionRationale(
                    activity.getString(R.string.permission_camera_rationale),
                    CAMERA_PERMISSIONS,
                    REQUEST_CAMERA_PERMISSION
                )
            } else {
                ActivityCompat.requestPermissions(
                    activity,
                    CAMERA_PERMISSIONS,
                    REQUEST_CAMERA_PERMISSION
                )
            }
        }
    }

    /**
     * Request microphone permission
     */
    fun requestMicrophonePermission() {
        if (!arePermissionsGranted(MICROPHONE_PERMISSIONS)) {
            if (shouldShowRationale(MICROPHONE_PERMISSIONS)) {
                showPermissionRationale(
                    activity.getString(R.string.permission_microphone_rationale),
                    MICROPHONE_PERMISSIONS,
                    REQUEST_MICROPHONE_PERMISSION
                )
            } else {
                ActivityCompat.requestPermissions(
                    activity,
                    MICROPHONE_PERMISSIONS,
                    REQUEST_MICROPHONE_PERMISSION
                )
            }
        }
    }

    /**
     * Request location permission
     */
    fun requestLocationPermission() {
        if (!arePermissionsGranted(LOCATION_PERMISSIONS)) {
            if (shouldShowRationale(LOCATION_PERMISSIONS)) {
                showPermissionRationale(
                    activity.getString(R.string.permission_location_rationale),
                    LOCATION_PERMISSIONS,
                    REQUEST_LOCATION_PERMISSION
                )
            } else {
                ActivityCompat.requestPermissions(
                    activity,
                    LOCATION_PERMISSIONS,
                    REQUEST_LOCATION_PERMISSION
                )
            }
        }
    }

    /**
     * Request storage permission
     */
    fun requestStoragePermission() {
        if (!arePermissionsGranted(STORAGE_PERMISSIONS)) {
            if (shouldShowRationale(STORAGE_PERMISSIONS)) {
                showPermissionRationale(
                    activity.getString(R.string.permission_storage_rationale),
                    STORAGE_PERMISSIONS,
                    REQUEST_STORAGE_PERMISSION
                )
            } else {
                ActivityCompat.requestPermissions(
                    activity,
                    STORAGE_PERMISSIONS,
                    REQUEST_STORAGE_PERMISSION
                )
            }
        }
    }

    /**
     * Request all required permissions at once
     */
    fun requestAllPermissions() {
        val permissionsToRequest = ALL_PERMISSIONS.filter { !isPermissionGranted(it) }
        if (permissionsToRequest.isNotEmpty()) {
            ActivityCompat.requestPermissions(
                activity,
                permissionsToRequest.toTypedArray(),
                REQUEST_ALL_PERMISSIONS
            )
        }
    }

    /**
     * Check if we should show permission rationale
     */
    private fun shouldShowRationale(permissions: Array<String>): Boolean {
        return permissions.any {
            ActivityCompat.shouldShowRequestPermissionRationale(activity, it)
        }
    }

    /**
     * Show permission rationale dialog
     */
    private fun showPermissionRationale(
        message: String,
        permissions: Array<String>,
        requestCode: Int
    ) {
        AlertDialog.Builder(activity)
            .setTitle(R.string.permission_denied_title)
            .setMessage(message)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                ActivityCompat.requestPermissions(activity, permissions, requestCode)
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    /**
     * Show dialog to open app settings when permission is permanently denied
     */
    fun showPermissionDeniedDialog() {
        AlertDialog.Builder(activity)
            .setTitle(R.string.permission_denied_title)
            .setMessage(R.string.permission_denied_message)
            .setPositiveButton(R.string.permission_go_to_settings) { _, _ ->
                openAppSettings()
            }
            .setNegativeButton(R.string.permission_cancel, null)
            .show()
    }

    /**
     * Open app settings page
     */
    private fun openAppSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", activity.packageName, null)
        }
        activity.startActivity(intent)
    }

    /**
     * Check if permission was permanently denied
     */
    fun wasPermissionPermanentlyDenied(permission: String): Boolean {
        return !isPermissionGranted(permission) &&
                !ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)
    }
}
