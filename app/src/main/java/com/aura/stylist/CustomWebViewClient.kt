package com.aura.stylist

import android.graphics.Bitmap
import android.view.View
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ProgressBar
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Button

/**
 * Custom WebViewClient to handle page loading events and errors
 */
class CustomWebViewClient(
    private val progressBar: ProgressBar,
    private val errorView: LinearLayout,
    private val errorMessage: TextView,
    private val retryButton: Button,
    private val onRetry: () -> Unit
) : WebViewClient() {

    override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
        // Allow all URLs to load in the WebView
        // For specific external URLs, you can add logic to open in external browser
        return false
    }

    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
        super.onPageStarted(view, url, favicon)

        // Show progress bar
        progressBar.visibility = View.VISIBLE
        progressBar.progress = 0

        // Hide error view
        errorView.visibility = View.GONE
        view?.visibility = View.VISIBLE
    }

    override fun onPageFinished(view: WebView?, url: String?) {
        super.onPageFinished(view, url)

        // Hide progress bar
        progressBar.visibility = View.GONE
        progressBar.progress = 100

        // Inject JavaScript to detect WebView
        view?.evaluateJavascript(
            """
            (function() {
                window.isAndroidWebView = true;
                window.dispatchEvent(new Event('androidWebViewReady'));
            })();
            """.trimIndent(),
            null
        )
    }

    override fun onReceivedError(
        view: WebView?,
        request: WebResourceRequest?,
        error: WebResourceError?
    ) {
        super.onReceivedError(view, request, error)

        // Only show error for main frame
        if (request?.isForMainFrame == true) {
            showError(error?.description?.toString() ?: "Unknown error")
        }
    }

    override fun onPageCommitVisible(view: WebView?, url: String?) {
        super.onPageCommitVisible(view, url)

        // Page is now visible to the user
        progressBar.visibility = View.GONE
    }

    /**
     * Show error view with message
     */
    private fun showError(message: String) {
        errorView.visibility = View.VISIBLE
        errorMessage.text = message

        // Hide WebView
        errorView.post {
            val webView = (errorView.parent as? View)?.findViewById<WebView>(R.id.webView)
            webView?.visibility = View.GONE
        }

        // Set retry button click listener
        retryButton.setOnClickListener {
            errorView.visibility = View.GONE
            onRetry()
        }
    }
}
