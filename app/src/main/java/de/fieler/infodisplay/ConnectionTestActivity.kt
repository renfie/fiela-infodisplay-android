package de.fieler.infodisplay

import android.app.Activity
import android.graphics.Color
import android.net.http.SslError
import android.os.Bundle
import android.security.KeyChain
import android.webkit.*
import android.widget.*

/** Foreground WebView test: choose a certificate using the real TLS request. */
class ConnectionTestActivity : Activity() {
    private lateinit var config: Config
    private lateinit var browser: WebView
    private lateinit var status: TextView
    private var generation = 0
    private var failed = false
    private var requested = false
    private var supplied = false

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        config = Config(this)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(Color.rgb(17,24,39)) }
        status = TextView(this).apply { textSize = 16f; setPadding(16,16,16,16); setText(R.string.connecting) }
        root.addView(status)
        fun button(id: Int, action: () -> Unit) {
            root.addView(Button(this).apply { setText(id); setOnClickListener { action() } })
        }
        button(R.string.test_again) { startTest() }
        button(R.string.test_close) { finish() }
        browser = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = !config.autoplay
            settings.userAgentString += " FielaInfoDisplay/0.1.3"
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(v: WebView,url: String): Boolean {
                    if (Origin.parse(url) == config.origin) return false
                    showError(getString(R.string.redirect_blocked)); return true
                }
                override fun shouldOverrideUrlLoading(v: WebView,r: WebResourceRequest): Boolean =
                    if (r.isForMainFrame) shouldOverrideUrlLoading(v,r.url.toString())
                    else r.url.scheme !in listOf("https", "http", "about", "blob", "data")
                override fun onReceivedClientCertRequest(v: WebView,r: ClientCertRequest) {
                    val origin = config.origin
                    if (origin == null || origin.scheme != "https" ||
                        !r.host.equals(origin.host,true) || r.port != origin.port) {
                        r.ignore(); return
                    }
                    requested = true
                    val token = generation
                    status.setText(R.string.cert_requested)
                    KeyChain.choosePrivateKeyAlias(this@ConnectionTestActivity, { alias ->
                        runOnUiThread {
                            if (isFinishing || isDestroyed || token != generation) { r.ignore(); return@runOnUiThread }
                            if (alias == null) {
                                r.ignore(); showError(getString(R.string.cert_required))
                            } else {
                                ClientCertificates.load(this@ConnectionTestActivity,alias) { credential ->
                                    if (isFinishing || isDestroyed || token != generation) { r.ignore(); return@load }
                                    if (credential == null || config.origin != origin) {
                                        r.ignore(); showError(getString(R.string.cert_required))
                                    } else {
                                        config.setAlias(alias)
                                        supplied = true
                                        status.setText(R.string.cert_supplied)
                                        r.proceed(credential.key,credential.chain)
                                    }
                                }
                            }
                        }
                    },r.keyTypes,r.principals,r.host,r.port,config.alias)
                }
                override fun onReceivedSslError(v: WebView,h: SslErrorHandler,error: SslError) {
                    h.cancel(); showError(getString(R.string.tls_error))
                }
                override fun onReceivedError(v: WebView,r: WebResourceRequest,e: WebResourceError) {
                    if (android.os.Build.VERSION.SDK_INT >= 23 && r.isForMainFrame) showError(getString(R.string.test_network_error,e.errorCode,e.description.toString()))
                }
                @Suppress("DEPRECATION")
                override fun onReceivedError(v: WebView,code: Int,description: String,url: String) {
                    if (android.os.Build.VERSION.SDK_INT < 23) showError(getString(R.string.test_network_error,code,description))
                }
                override fun onReceivedHttpError(v: WebView,r: WebResourceRequest,e: WebResourceResponse) {
                    if (r.isForMainFrame) showError(getString(R.string.test_http_error,e.statusCode))
                }
                override fun onPageFinished(v: WebView,url: String) {
                    if (!failed && Origin.parse(url) == config.origin) {
                        status.setText(if (requested && supplied) R.string.test_cert_ok else R.string.test_page_ok)
                    }
                }
            }
        }
        root.addView(browser, LinearLayout.LayoutParams(-1,0,1f))
        setContentView(root)
        startTest()
    }
    private fun showError(message: String) {
        failed = true
        status.text = message
    }
    private fun startTest() {
        val token = ++generation
        failed = false; requested = false; supplied = false
        browser.stopLoading()
        status.setText(R.string.connecting)
        WebView.clearClientCertPreferences {
            if (!isFinishing && !isDestroyed && generation == token) browser.loadUrl(config.url)
        }
    }
    override fun onDestroy() {
        generation++
        browser.stopLoading()
        (browser.parent as? android.view.ViewGroup)?.removeView(browser)
        browser.destroy()
        super.onDestroy()
    }
}
