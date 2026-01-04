package com.aura.stylist

import android.Manifest
import android.net.Uri
import android.webkit.GeolocationPermissions
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.widget.ProgressBar
import android.view.View

/**
 * Custom WebChromeClient to handle permissions, file uploads, and progress
 */
class CustomWebChromeClient(
    private val permissionManager: PermissionManager,
    private val progressBar: ProgressBar,
    private val onFileChooser: (ValueCallback<Array<Uri>>?, PermissionRequest?) -> Unit,
    private val onPermissionRequest: (PermissionRequest) -> Unit
) : WebChromeClient() {

    private var geolocationCallback: GeolocationPermissions.Callback? = null
    private var geolocationOrigin: String? = null

    override fun onProgressChanged(view: WebView?, newProgress: Int) {
        super.onProgressChanged(view, newProgress)

        // Update progress bar
        if (newProgress < 100) {
            progressBar.visibility = View.VISIBLE
            progressBar.progress = newProgress
        } else {
            progressBar.visibility = View.GONE
        }
    }

    override fun onPermissionRequest(request: PermissionRequest?) {
        request?.let {
            val resources = it.resources

            // Handle different permission requests
            when {
                resources.contains(PermissionRequest.RESOURCE_VIDEO_CAPTURE) -> {
                    handleCameraPermission(it)
                }
                resources.contains(PermissionRequest.RESOURCE_AUDIO_CAPTURE) -> {
                    handleMicrophonePermission(it)
                }
                resources.contains(PermissionRequest.RESOURCE_VIDEO_CAPTURE) &&
                resources.contains(PermissionRequest.RESOURCE_AUDIO_CAPTURE) -> {
                    handleCameraAndMicrophonePermission(it)
                }
                else -> {
                    // Delegate to activity
                    onPermissionRequest(it)
                }
            }
        }
    }

    override fun onGeolocationPermissionsShowPrompt(
        origin: String?,
        callback: GeolocationPermissions.Callback?
    ) {
        geolocationCallback = callback
        geolocationOrigin = origin

        // Check if location permission is granted
        if (permissionManager.arePermissionsGranted(PermissionManager.LOCATION_PERMISSIONS)) {
            callback?.invoke(origin, true, false)
        } else {
            // Request location permission
            permissionManager.requestLocationPermission()
        }
    }

    override fun onGeolocationPermissionsHidePrompt() {
        geolocationCallback = null
        geolocationOrigin = null
    }

    override fun onShowFileChooser(
        webView: WebView?,
        filePathCallback: ValueCallback<Array<Uri>>?,
        fileChooserParams: FileChooserParams?
    ): Boolean {
        // Delegate file chooser to activity
        onFileChooser(filePathCallback, null)
        return true
    }

    /**
     * Handle camera permission for WebRTC
     */
    private fun handleCameraPermission(request: PermissionRequest) {
        if (permissionManager.arePermissionsGranted(PermissionManager.CAMERA_PERMISSIONS)) {
            request.grant(request.resources)
        } else {
            permissionManager.requestCameraPermission()
            // Store request to grant after permission is granted
            onPermissionRequest(request)
        }
    }

    /**
     * Handle microphone permission for WebRTC
     */
    private fun handleMicrophonePermission(request: PermissionRequest) {
        if (permissionManager.arePermissionsGranted(PermissionManager.MICROPHONE_PERMISSIONS)) {
            request.grant(request.resources)
        } else {
            permissionManager.requestMicrophonePermission()
            // Store request to grant after permission is granted
            onPermissionRequest(request)
        }
    }

    /**
     * Handle camera and microphone permissions for WebRTC
     */
    private fun handleCameraAndMicrophonePermission(request: PermissionRequest) {
        val cameraGranted = permissionManager.arePermissionsGranted(PermissionManager.CAMERA_PERMISSIONS)
        val micGranted = permissionManager.arePermissionsGranted(PermissionManager.MICROPHONE_PERMISSIONS)

        if (cameraGranted && micGranted) {
            request.grant(request.resources)
        } else {
            // Request both permissions
            if (!cameraGranted) {
                permissionManager.requestCameraPermission()
            }
            if (!micGranted) {
                permissionManager.requestMicrophonePermission()
            }
            // Store request to grant after permissions are granted
            onPermissionRequest(request)
        }
    }

    /**
     * Handle location permission callback
     */
    fun handleLocationPermissionResult(granted: Boolean) {
        geolocationCallback?.invoke(geolocationOrigin, granted, false)
        geolocationCallback = null
        geolocationOrigin = null
    }
}
