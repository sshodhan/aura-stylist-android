package com.aura.stylist

import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebSettings
import android.webkit.WebView
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

/**
 * Main activity that hosts the WebView container
 */
class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var progressBar: ProgressBar
    private lateinit var errorView: LinearLayout
    private lateinit var errorMessage: TextView
    private lateinit var retryButton: Button
    private lateinit var permissionManager: PermissionManager
    private lateinit var customWebChromeClient: CustomWebChromeClient

    private var filePathCallback: ValueCallback<Array<Uri>>? = null
    private var pendingPermissionRequest: PermissionRequest? = null

    // File picker launcher
    private val filePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        filePathCallback?.onReceiveValue(uris.toTypedArray())
        filePathCallback = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize views
        webView = findViewById(R.id.webView)
        progressBar = findViewById(R.id.progressBar)
        errorView = findViewById(R.id.errorView)
        errorMessage = findViewById(R.id.errorMessage)
        retryButton = findViewById(R.id.retryButton)

        // Initialize permission manager
        permissionManager = PermissionManager(this)

        // Set up WebView
        setupWebView()

        // Handle back button
        setupBackButton()

        // Load web app
        loadWebApp()
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView() {
        webView.settings.apply {
            // Enable JavaScript
            javaScriptEnabled = true

            // Enable DOM storage
            domStorageEnabled = true

            // Enable database
            databaseEnabled = true

            // Enable caching
            cacheMode = WebSettings.LOAD_DEFAULT
            setAppCacheEnabled(true)

            // Enable zoom
            builtInZoomControls = true
            displayZoomControls = false
            setSupportZoom(true)

            // Enable file access
            allowFileAccess = true
            allowContentAccess = true

            // Enable geolocation
            setGeolocationEnabled(true)

            // Media playback
            mediaPlaybackRequiresUserGesture = false

            // Mixed content (for development)
            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW

            // User agent
            userAgentString = "$userAgentString AuraStylist/1.0"

            // Load images automatically
            loadsImagesAutomatically = true
            blockNetworkImage = false

            // Use wide viewport
            useWideViewPort = true
            loadWithOverviewMode = true

            // Text size
            textZoom = 100
        }

        // Set custom WebViewClient
        webView.webViewClient = CustomWebViewClient(
            progressBar = progressBar,
            errorView = errorView,
            errorMessage = errorMessage,
            retryButton = retryButton,
            onRetry = { loadWebApp() }
        )

        // Set custom WebChromeClient
        customWebChromeClient = CustomWebChromeClient(
            permissionManager = permissionManager,
            progressBar = progressBar,
            onFileChooser = { callback, _ ->
                filePathCallback = callback
                filePickerLauncher.launch("image/*")
            },
            onPermissionRequest = { request ->
                pendingPermissionRequest = request
            }
        )
        webView.webChromeClient = customWebChromeClient

        // Add JavaScript interface
        webView.addJavascriptInterface(
            AndroidJavaScriptInterface(this, permissionManager),
            "AndroidInterface"
        )
    }

    private fun loadWebApp() {
        val url = getWebAppUrl()
        webView.loadUrl(url)
    }

    private fun getWebAppUrl(): String {
        return when (BuildConfig.BUILD_TYPE) {
            "debug" -> BuildConfig.WEB_URL_DEV
            "staging" -> BuildConfig.WEB_URL_STAGING
            else -> BuildConfig.WEB_URL_PROD
        }
    }

    private fun setupBackButton() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack()
                } else {
                    showExitConfirmation()
                }
            }
        })
    }

    private fun showExitConfirmation() {
        AlertDialog.Builder(this)
            .setMessage(R.string.webview_exit_confirmation)
            .setPositiveButton(R.string.webview_yes) { _, _ ->
                finish()
            }
            .setNegativeButton(R.string.webview_no, null)
            .show()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        when (requestCode) {
            PermissionManager.REQUEST_CAMERA_PERMISSION,
            PermissionManager.REQUEST_MICROPHONE_PERMISSION,
            PermissionManager.REQUEST_STORAGE_PERMISSION -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // Permission granted, grant WebView permission request
                    pendingPermissionRequest?.grant(pendingPermissionRequest?.resources)
                    pendingPermissionRequest = null
                } else {
                    // Permission denied
                    pendingPermissionRequest?.deny()
                    pendingPermissionRequest = null

                    // Check if permanently denied
                    if (permissions.isNotEmpty() &&
                        permissionManager.wasPermissionPermanentlyDenied(permissions[0])
                    ) {
                        permissionManager.showPermissionDeniedDialog()
                    }
                }
            }

            PermissionManager.REQUEST_LOCATION_PERMISSION -> {
                val granted = grantResults.isNotEmpty() &&
                        grantResults[0] == PackageManager.PERMISSION_GRANTED
                customWebChromeClient.handleLocationPermissionResult(granted)

                if (!granted && permissions.isNotEmpty() &&
                    permissionManager.wasPermissionPermanentlyDenied(permissions[0])
                ) {
                    permissionManager.showPermissionDeniedDialog()
                }
            }

            PermissionManager.REQUEST_ALL_PERMISSIONS -> {
                // Handle multiple permissions result
                val allGranted = grantResults.all { it == PackageManager.PERMISSION_GRANTED }
                if (allGranted) {
                    pendingPermissionRequest?.grant(pendingPermissionRequest?.resources)
                    pendingPermissionRequest = null
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        webView.onResume()
    }

    override fun onPause() {
        super.onPause()
        webView.onPause()
    }

    override fun onDestroy() {
        super.onDestroy()
        webView.destroy()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        webView.saveState(outState)
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        webView.restoreState(savedInstanceState)
    }
}
