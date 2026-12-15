package de.fieler.infodisplay

import android.content.Context
import android.graphics.Color
import android.net.ConnectivityManager
import android.media.AudioManager
import android.net.http.SslError
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.service.dreams.DreamService
import android.view.View
import android.view.MotionEvent
import android.view.GestureDetector
import android.view.KeyEvent
import android.view.ViewGroup
import android.view.WindowManager
import android.webkit.*
import android.widget.FrameLayout

/** Adapted from ExtTrace/web-screensaver-android (MIT, copyright 2026 ExtTrace). */
class InfoDreamService : DreamService() {
    private val handler = Handler(Looper.getMainLooper())
    private var web: WebView? = null
    private var status: OfflinePanel? = null
    private var content: KioskFrame? = null
    private var shiftPixels = 0
    private var shiftIndex = 0
    private val shiftOffsets = arrayOf(0 to 0, -1 to -1, 0 to -1, 1 to -1, 1 to 0, 1 to 1, 0 to 1, -1 to 1, -1 to 0)
    private var active = false
    private var loaded = false
    private var loading = false
    private var reason = R.string.connecting
    private var retryAt = 0L
    private var loadDeadline = 0L
    private var nextProbe = 0L
    private var probeDeadline = 0L
    private var probeId = 0
    private var epoch = 0
    private var lastNetwork = true
    private lateinit var config: Config
    private var gestures: GestureDetector? = null
    private var previousVolume: Int? = null
    private var appliedVolume: Int? = null
    private val audioManager get() = getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private val shift = object : Runnable {
        override fun run() {
            if (!active || !config.pixelShift) return
            shiftIndex = (shiftIndex + 1) % shiftOffsets.size
            val (x,y) = shiftOffsets[shiftIndex]
            content?.translationX = (x*shiftPixels).toFloat()
            content?.translationY = (y*shiftPixels).toFloat()
            handler.postDelayed(this,60000L)
        }
    }

    @Suppress("DEPRECATION")
    private fun networkConnected(): Boolean = try {
        (getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager).activeNetworkInfo?.isConnected == true
    } catch (_: Exception) { true }

    private val tick = object : Runnable {
        override fun run() {
            if (!active) return
            val now = SystemClock.elapsedRealtime()
            val network = networkConnected()
            if (!network && (loaded || loading)) fail(R.string.offline_detail,true)
            if (network && !lastNetwork && retryAt > 0) retryAt = now
            lastNetwork = network
            if (retryAt > 0 && now >= retryAt) loadDisplay()
            if (loading && now >= loadDeadline) fail(R.string.offline_detail,true)
            if (loaded) {
                if (probeDeadline > 0 && now >= probeDeadline) fail(R.string.offline_detail,true)
                else if (probeDeadline > 0) pollProbe()
                else if (now >= nextProbe) startProbe()
            }
            refreshStatus()
            handler.postDelayed(this,1000L)
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        config = Config(this)
        isInteractive = config.interactive
        gestures = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(e: MotionEvent): Boolean = true
            override fun onDoubleTap(e: MotionEvent): Boolean { finish(); return true }
        })
        isFullscreen = true
        isScreenBright = true
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window?.let { w ->
            val attrs = w.attributes
            attrs.screenBrightness = config.brightness/100f
            w.attributes = attrs
        }
        val frame = FrameLayout(this).apply { setBackgroundColor(Color.BLACK) }
        val panel = KioskFrame(this,config).apply { setBackgroundColor(Color.BLACK) }
        content = panel
        shiftPixels = if (config.pixelShift) (6*resources.displayMetrics.density).toInt().coerceAtLeast(1) else 0
        frame.addView(panel,FrameLayout.LayoutParams(-1,-1).apply {
            setMargins(shiftPixels,shiftPixels,shiftPixels,shiftPixels)
        })
        val view = WebView(this).apply {
            setBackgroundColor(Color.BLACK)
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                mediaPlaybackRequiresUserGesture = !config.autoplay
                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                allowFileAccess = false
                allowContentAccess = false
                setSupportZoom(false)
                useWideViewPort = true
                loadWithOverviewMode = true
                textZoom = 100
                if (config.desktop) {
                    userAgentString = userAgentString
                        .replace(Regex("\\(Linux; Android[^)]*\\)"),"(X11; Linux x86_64)")
                        .replace(" Mobile","")
                }
                userAgentString = userAgentString + " FielaInfoDisplay/0.1.3"
            }
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(v: WebView, url: String): Boolean =
                    Origin.parse(url) != config.origin
                override fun shouldOverrideUrlLoading(v: WebView, request: WebResourceRequest): Boolean =
                    if (request.isForMainFrame) Origin.parse(request.url.toString()) != config.origin
                    else request.url.scheme !in listOf("https", "http", "about", "blob", "data")

                override fun onPageFinished(v: WebView, url: String) {
                    if (!active || !loading || Origin.parse(url) != config.origin) return
                    loading = false
                    loaded = true
                    retryAt = 0
                    nextProbe = SystemClock.elapsedRealtime()+20000L
                    status?.visibility = View.GONE
                }
                override fun onReceivedError(v: WebView, request: WebResourceRequest, error: WebResourceError) {
                    if (android.os.Build.VERSION.SDK_INT >= 23 && request.isForMainFrame && (loaded || loading)) {
                        if (error.errorCode == ERROR_FAILED_SSL_HANDSHAKE) fail(R.string.tls_handshake,false)
                        else fail(R.string.offline_detail,true)
                    }
                }
                @Suppress("DEPRECATION")
                override fun onReceivedError(v: WebView, errorCode: Int, description: String, failingUrl: String) {
                    if (android.os.Build.VERSION.SDK_INT < 23 && (loaded || loading)) fail(R.string.offline_detail,true)
                }
                override fun onReceivedHttpError(v: WebView, request: WebResourceRequest, error: WebResourceResponse) {
                    if (!request.isForMainFrame || (!loaded && !loading)) return
                    if (error.statusCode >= 500) fail(R.string.offline_detail,true)
                    else if (error.statusCode in 400..499) fail(if (error.statusCode == 400 && config.origin?.scheme == "https") R.string.cert_rejected else R.string.access_error,false)
                }
                override fun onReceivedSslError(v: WebView, h: SslErrorHandler, error: SslError) {
                    h.cancel()
                    if (loaded || loading) fail(R.string.tls_error,false)
                }
                override fun onReceivedClientCertRequest(v: WebView, request: ClientCertRequest) {
                    val origin = config.origin
                    val alias = config.alias
                    if (origin == null || origin.scheme != "https" ||
                        !request.host.equals(origin.host,ignoreCase = true) || request.port != origin.port) {
                        request.ignore(); return
                    }
                    if (alias == null) {
                        request.ignore(); fail(R.string.cert_required,false); return
                    }
                    val token = epoch
                    ClientCertificates.load(this@InfoDreamService,alias) { credential ->
                        if (web !== v || !active || token != epoch) { request.ignore(); return@load }
                        if (config.origin == origin && config.alias == alias && credential != null) {
                            request.proceed(credential.key,credential.chain)
                        } else {
                            request.ignore(); fail(R.string.cert_required,false)
                        }
                    }
                }
            }
        }
        web = view
        panel.browser = view
        panel.addView(view)
        status = OfflinePanel(this).apply { visibility = View.VISIBLE }
        panel.overlay = status
        panel.addView(status)
        setContentView(frame)
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        if (!::config.isInitialized || !config.interactive) return super.dispatchTouchEvent(event)
        // Forward touches to the page as well as detecting the exit gesture.
        gestures?.onTouchEvent(event)
        return super.dispatchTouchEvent(event)
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (config.volumeKeys && event.keyCode in listOf(KeyEvent.KEYCODE_VOLUME_UP, KeyEvent.KEYCODE_VOLUME_DOWN, KeyEvent.KEYCODE_VOLUME_MUTE)) {
            if (event.action == KeyEvent.ACTION_DOWN) {
                try {
                    val direction = when(event.keyCode) {
                        KeyEvent.KEYCODE_VOLUME_UP -> AudioManager.ADJUST_RAISE
                        KeyEvent.KEYCODE_VOLUME_DOWN -> AudioManager.ADJUST_LOWER
                        else -> if (android.os.Build.VERSION.SDK_INT >= 23) AudioManager.ADJUST_TOGGLE_MUTE else AudioManager.ADJUST_SAME
                    }
                    audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC,direction,0)
                    if (previousVolume != null) appliedVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                } catch (_: Exception) {}
            }
            return true
        }
        if (event.keyCode == KeyEvent.KEYCODE_BACK && event.action == KeyEvent.ACTION_UP) {
            finish(); return true
        }
        return super.dispatchKeyEvent(event)
    }

    private fun refreshStatus() {
        val s = status ?: return
        if (s.visibility != View.VISIBLE) return
        // Never expose query parameters, paths, or display tokens on the lock screen.
        val target = config.origin?.let { o ->
            o.scheme+"://"+o.host+(if ((o.scheme=="https" && o.port==443) || (o.scheme=="http" && o.port==80)) "" else ":"+o.port)
        } ?: ""
        val seconds = if (retryAt > 0) ((retryAt-SystemClock.elapsedRealtime()+999)/1000).toInt().coerceAtLeast(0) else null
        s.update(reason,target,seconds,loading)
    }
    private fun loadDisplay() {
        if (!active) return
        retryAt = 0
        if (config.origin == null) { fail(R.string.invalid_url,false); return }
        if (!networkConnected()) { fail(R.string.offline_detail,true); return }
        epoch++
        loaded = false
        loading = true
        probeDeadline = 0
        loadDeadline = SystemClock.elapsedRealtime()+30000L
        reason = R.string.connecting
        status?.visibility = View.VISIBLE
        refreshStatus()
        web?.loadUrl(config.url)
    }
    private fun fail(message: Int,reconnect: Boolean) {
        if (!active) return
        epoch++
        loaded = false
        loading = false
        probeDeadline = 0
        reason = message
        retryAt = if (reconnect) SystemClock.elapsedRealtime()+15000L else 0L
        web?.stopLoading()
        status?.visibility = View.VISIBLE
        refreshStatus()
    }

    // Same-origin HEAD in the existing WebView session: no parallel TLS stack
    // and no loss of the selected client certificate. No reload on success.
    private fun startProbe() {
        val v = web ?: return
        if (Origin.parse(v.url ?: "") != config.origin) return
        val id = ++probeId
        probeDeadline = SystemClock.elapsedRealtime()+15000L
        v.evaluateJavascript("""
            (function(){
              var id=$id;
              window.__fielaDisplayHealth={id:id,state:'pending'};
              fetch(location.href,{method:'HEAD',cache:'no-store',credentials:'same-origin',redirect:'error'})
                .then(function(r){if(window.__fielaDisplayHealth.id===id) window.__fielaDisplayHealth.state=r.status>=500?'fail':'ok';})
                .catch(function(){if(window.__fielaDisplayHealth.id===id) window.__fielaDisplayHealth.state='fail';});
            })();
        """.trimIndent(),null)
    }
    private fun pollProbe() {
        val v = web ?: return
        val token = epoch
        val id = probeId
        v.evaluateJavascript("(function(){var p=window.__fielaDisplayHealth;return p&&p.id==="+id+"?p.state:'pending';})()") { result ->
            if (!active || !loaded || token != epoch || id != probeId || probeDeadline == 0L) return@evaluateJavascript
            when(result) {
                "\"ok\"" -> { probeDeadline = 0; nextProbe = SystemClock.elapsedRealtime()+20000L }
                "\"fail\"" -> fail(R.string.offline_detail,true)
            }
        }
    }

    override fun onDreamingStarted() {
        super.onDreamingStarted()
        active = true
        if (config.manageVolume && previousVolume == null) {
            try {
                previousVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                val target = (max * config.mediaVolume / 100f + 0.5f).toInt().coerceIn(0,max)
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC,target,0)
                appliedVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
            } catch (_: Exception) { previousVolume = null; appliedVolume = null }
        }
        lastNetwork = networkConnected()
        web?.onResume()
        shiftIndex = 0
        content?.translationX = 0f
        content?.translationY = 0f
        handler.removeCallbacksAndMessages(null)
        if (config.pixelShift) handler.postDelayed(shift,60000L)
        loadDisplay()
        handler.post(tick)
    }
    private fun restoreVolume() {
        val old = previousVolume
        val applied = appliedVolume
        previousVolume = null
        appliedVolume = null
        if (old != null && applied != null && config.restoreVolume) {
            try {
                if (audioManager.getStreamVolume(AudioManager.STREAM_MUSIC) == applied)
                    audioManager.setStreamVolume(AudioManager.STREAM_MUSIC,old,0)
            } catch (_: Exception) {}
        }
    }

    override fun onDreamingStopped() {
        restoreVolume()
        active = false
        epoch++
        handler.removeCallbacksAndMessages(null)
        web?.stopLoading()
        web?.onPause()
        super.onDreamingStopped()
    }
    override fun onDetachedFromWindow() {
        restoreVolume()
        active = false
        epoch++
        handler.removeCallbacksAndMessages(null)
        web?.let { v ->
            v.stopLoading()
            (v.parent as? ViewGroup)?.removeView(v)
            v.destroy()
        }
        web = null; status = null; content = null; gestures = null
        super.onDetachedFromWindow()
    }
}
