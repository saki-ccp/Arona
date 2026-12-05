package com.webview.browser

import android.content.Intent
import android.graphics.Bitmap
import android.net.http.SslError
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.webkit.SslErrorHandler
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.doOnPreDraw

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 完全隐藏 ActionBar
        supportActionBar?.hide()

        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        val url = prefs.getString("url", null)?.let(::normalizeWebUrl)

        if (url == null) {
            openSettings()
            finish()
            return
        }

        setContentView(R.layout.activity_main)
        val loadingPanel = findViewById<View>(R.id.loadingPanel)
        // 先画出加载提示，再初始化 WebView，避免首次启动时留在空白画面。
        loadingPanel.doOnPreDraw {
            loadingPanel.post {
                if (!isFinishing && !isDestroyed) startWebView(url, loadingPanel)
            }
        }
    }

    private fun startWebView(url: String, loadingPanel: View) {
        val webView = WebView(this)
        findViewById<FrameLayout>(R.id.webContent).addView(webView, MATCH_PARENT, MATCH_PARENT)
        val errorPanel = findViewById<View>(R.id.loadErrorPanel)
        val errorMessage = findViewById<TextView>(R.id.loadErrorMessage)
        var failedUrl: String? = null
        var attempt = 0L

        fun setLoading(loading: Boolean) {
            loadingPanel.visibility = if (loading) View.VISIBLE else View.GONE
            webView.importantForAccessibility = if (loading) {
                View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
            } else {
                View.IMPORTANT_FOR_ACCESSIBILITY_AUTO
            }
        }

        setLoading(true)

        fun clearLoadError() {
            failedUrl = null
            errorPanel.visibility = View.GONE
            webView.visibility = View.VISIBLE
        }

        findViewById<View>(R.id.retryButton).setOnClickListener {
            val retryUrl = failedUrl ?: return@setOnClickListener
            clearLoadError()
            attempt++
            setLoading(true)
            if (webView.url == retryUrl) webView.reload() else webView.loadUrl(retryUrl)
        }

        findViewById<View>(R.id.editUrlButton).setOnClickListener {
            openSettings()
        }

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            // 网页按自身字号显示，系统字体大小仍适用于原生界面。
            textZoom = 100
            setSupportZoom(true)
            builtInZoomControls = true
            displayZoomControls = false
            useWideViewPort = true
            loadWithOverviewMode = true
            cacheMode = WebSettings.LOAD_DEFAULT
        }

        webView.webViewClient = object : WebViewClient() {
            private var pageUrl: String = url

            override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
                pageUrl = url
                // 同一次请求的 HTTP 错误可能比 onPageStarted 更早到达。
                val failedPage = failedUrl?.substringBefore('#')
                if (failedPage != null && failedPage != url.substringBefore('#')) clearLoadError()
            }

            override fun onPageFinished(view: WebView, url: String) {
                if (failedUrl != null || loadingPanel.visibility != View.VISIBLE) return

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    view.postVisualStateCallback(attempt, PageReadyCallback { requestId ->
                        if (requestId == attempt && failedUrl == null) setLoading(false)
                    })
                } else {
                    setLoading(false)
                }
            }

            @Suppress("OVERRIDE_DEPRECATION")
            override fun onReceivedError(view: WebView, code: Int, description: String, failingUrl: String) {
                showError(failingUrl, getString(R.string.load_error))
            }

            override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
                if (request.isForMainFrame) showError(request.url.toString(), getString(R.string.load_error))
            }

            override fun onReceivedHttpError(view: WebView, request: WebResourceRequest, response: WebResourceResponse) {
                if (request.isForMainFrame) {
                    showError(request.url.toString(), getString(R.string.load_http_error, response.statusCode))
                }
            }

            override fun onReceivedSslError(view: WebView, handler: SslErrorHandler, error: SslError) {
                handler.cancel()
                if (error.url.substringBefore('#') == pageUrl.substringBefore('#')) {
                    showError(pageUrl, getString(R.string.load_ssl_error))
                }
            }

            private fun showError(url: String, message: String) {
                failedUrl = url
                errorMessage.text = message
                setLoading(false)
                webView.visibility = View.INVISIBLE
                errorPanel.visibility = View.VISIBLE
            }
        }
        webView.webChromeClient = WebChromeClient()
        webView.loadUrl(url)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView.canGoBack()) {
                    clearLoadError()
                    setLoading(false)
                    webView.goBack()
                } else if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N_MR1) {
                    AlertDialog.Builder(this@MainActivity)
                        .setItems(arrayOf(getString(R.string.edit_url), getString(R.string.exit_app))) { _, item ->
                            if (item == 0) openSettings() else finish()
                        }
                        .show()
                } else {
                    isEnabled = false
                    try {
                        onBackPressedDispatcher.onBackPressed()
                    } finally {
                        isEnabled = true
                    }
                }
            }
        })
    }

    private fun openSettings() {
        startActivity(Intent(this, SettingsActivity::class.java))
    }

    @RequiresApi(Build.VERSION_CODES.M)
    private class PageReadyCallback(private val onReady: (Long) -> Unit) : WebView.VisualStateCallback() {
        override fun onComplete(requestId: Long) = onReady(requestId)
    }
}
