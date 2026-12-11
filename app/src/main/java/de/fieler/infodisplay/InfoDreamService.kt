package de.fieler.infodisplay

import android.graphics.Color
import android.net.http.SslError
import android.os.Handler
import android.os.Looper
import android.security.KeyChain
import android.service.dreams.DreamService
import android.view.Gravity
import android.view.ViewGroup
import android.view.WindowManager
import android.webkit.*
import android.widget.FrameLayout
import android.widget.TextView

/**
 * Adapted from ExtTrace/web-screensaver-android (MIT, copyright 2026 ExtTrace).
 * WebView presentation via DreamService; certificate keys remain in Android KeyChain.
 */
class InfoDreamService : DreamService() {
    private val handler = Handler(Looper.getMainLooper())
    private var web: WebView? = null
    private var status: TextView? = null
    private var active = false
    private var retryAllowed = true
    private lateinit var config: Config
    private val retry = Runnable {
        if (active && retryAllowed) loadDisplay()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        config = Config(this)
        isInteractive = config.interactive
        isFullscreen = true
        isScreenBright = true
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window?.let { w ->
            val attrs = w.attributes
            attrs.screenBrightness = config.brightness / 100f
            w.attributes = attrs
        }
        val frame = FrameLayout(this).apply { setBackgroundColor(Color.BLACK) }
        val view = WebView(this).apply {
            setBackgroundColor(Color.BLACK)
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                allowFileAccess = false
                allowContentAccess = false
                setSupportZoom(false)
                useWideViewPort = true
                loadWithOverviewMode = true
            }
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(v: WebView, url: String): Boolean =
                    Origin.parse(url) != config.origin
                override fun shouldOverrideUrlLoading(v: WebView, request: WebResourceRequest): Boolean =
                    Origin.parse(request.url.toString()) != config.origin

                override fun onPageFinished(v: WebView, url: String) {
                    if (retryAllowed && !handler.hasCallbacksCompat()) status?.visibility = android.view.View.GONE
                }

                override fun onReceivedError(v: WebView, request: WebResourceRequest, error: WebResourceError) {
                    if (request.isForMainFrame && retryAllowed) fail(R.string.connection_error, true)
                }
                @Suppress("DEPRECATION")
                override fun onReceivedError(v: WebView, errorCode: Int, description: String, failingUrl: String) {
                    if (android.os.Build.VERSION.SDK_INT < 23 && retryAllowed) fail(R.string.connection_error, true)
                }
                override fun onReceivedHttpError(v: WebView, request: WebResourceRequest, error: WebResourceResponse) {
                    if (request.isForMainFrame && error.statusCode >= 500 && retryAllowed) fail(R.string.connection_error, true)
                    else if (request.isForMainFrame && error.statusCode in 400..499) fail(R.string.access_error, false)
                }
                override fun onReceivedSslError(v: WebView, h: SslErrorHandler, error: SslError) {
                    h.cancel()
                    fail(R.string.tls_error, false)
                }
                override fun onReceivedClientCertRequest(v: WebView, request: ClientCertRequest) {
                    val origin = config.origin
                    val alias = config.alias
                    if (origin == null || origin.scheme != "https" ||
                        !request.host.equals(origin.host, ignoreCase = true) || request.port != origin.port) {
                        request.ignore()
                        return
                    }
                    if (alias == null) {
                        request.ignore()
                        fail(R.string.cert_required, false)
                        return
                    }
                    Thread {
                        val key = try { KeyChain.getPrivateKey(this@InfoDreamService, alias) } catch (_: Exception) { null }
                        val chain = try { KeyChain.getCertificateChain(this@InfoDreamService, alias) } catch (_: Exception) { null }
                        handler.post {
                            if (web !== v || !active) return@post
                            if (config.origin == origin && config.alias == alias && key != null && !chain.isNullOrEmpty()) {
                                request.proceed(key, chain)
                            } else {
                                request.ignore()
                                fail(R.string.cert_required, false)
                            }
                        }
                    }.start()
                }
            }
        }
        web = view
        frame.addView(view, FrameLayout.LayoutParams(-1,-1))
        status = TextView(this).apply {
            setTextColor(Color.WHITE); setBackgroundColor(Color.rgb(17,24,39))
            textSize = 18f; gravity = Gravity.CENTER; setPadding(24,24,24,24)
            visibility = android.view.View.GONE
        }
        frame.addView(status, FrameLayout.LayoutParams(-1,-1))
        setContentView(frame)
    }

    private var retryScheduled = false
    private fun Handler.hasCallbacksCompat() = retryScheduled

    private fun loadDisplay() {
        retryScheduled = false
        if (config.origin == null) { fail(R.string.invalid_url, false); return }
        status?.visibility = android.view.View.GONE
        web?.loadUrl(config.url)
    }

    private fun fail(message: Int, reconnect: Boolean) {
        if (!active) return
        retryAllowed = reconnect
        handler.removeCallbacks(retry)
        retryScheduled = reconnect
        status?.setText(message)
        status?.visibility = android.view.View.VISIBLE
        if (reconnect) handler.postDelayed(retry, 15000L)
    }

    override fun onDreamingStarted() {
        super.onDreamingStarted()
        active = true
        retryAllowed = true
        web?.onResume()
        loadDisplay()
    }
    override fun onDreamingStopped() {
        active = false
        handler.removeCallbacksAndMessages(null)
        retryScheduled = false
        web?.stopLoading()
        web?.onPause()
        super.onDreamingStopped()
    }
    override fun onDetachedFromWindow() {
        active = false
        handler.removeCallbacksAndMessages(null)
        web?.let { v ->
            v.stopLoading()
            (v.parent as? ViewGroup)?.removeView(v)
            v.destroy()
        }
        web = null
        status = null
        super.onDetachedFromWindow()
    }
}
