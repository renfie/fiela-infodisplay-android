package de.fieler.infodisplay

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.content.res.ColorStateList
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.view.View
import android.view.WindowInsets
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.os.Bundle
import android.provider.Settings
import android.security.KeyChain
import android.text.InputType
import android.webkit.WebView
import android.widget.*

class SettingsActivity : Activity() {
    private lateinit var config: Config
    private lateinit var url: EditText
    private lateinit var brightness: SeekBar
    private lateinit var brightnessLabel: TextView
    private lateinit var interactive: Switch
    private lateinit var pixelShift: Switch
    private lateinit var certStatus: TextView
    private lateinit var kiosk: Switch
    private lateinit var rotate: Switch
    private lateinit var desktop: Switch
    private lateinit var zoom: SeekBar
    private lateinit var autoplay: Switch
    private lateinit var manageVolume: Switch
    private lateinit var mediaVolume: SeekBar
    private lateinit var restoreVolume: Switch
    private lateinit var volumeKeys: Switch

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        config = Config(this)
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE or
            WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN)
        val ink = Color.rgb(27,48,69)
        val muted = Color.rgb(72,94,113)
        val accent = Color.rgb(28,92,139)
        fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
            setColor(color); cornerRadius = dp(radius).toFloat()
        }
        val shell = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(238,247,252), Color.rgb(217,235,243)))
            isFocusableInTouchMode = true
        }
        if (Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(false)
            shell.setOnApplyWindowInsetsListener { view, insets ->
                val safe = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
                val ime = insets.getInsets(WindowInsets.Type.ime())
                view.setPadding(safe.left, safe.top, safe.right, maxOf(safe.bottom, ime.bottom))
                insets
            }
        }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18),dp(14),dp(18),dp(18))
        }
        val scroll = ScrollView(this).apply { isFillViewport = true; addView(root) }
        shell.addView(scroll, LinearLayout.LayoutParams(-1,0,1f))
        var section = root
        fun label(res: Int) = TextView(this).apply {
            setText(res); textSize = 15f; setTextColor(muted)
            setPadding(0,dp(5),0,dp(5)); section.addView(this)
        }
        fun group(title: Int) {
            section = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = rounded(Color.WHITE,18)
                setPadding(dp(16),dp(12),dp(16),dp(12))
            }
            root.addView(section,LinearLayout.LayoutParams(-1,-2).apply { topMargin = dp(12) })
            label(title).apply {
                textSize = 19f; setTextColor(ink); setTypeface(typeface,Typeface.BOLD)
            }
        }
        fun button(res: Int, action: () -> Unit) {
            section.addView(Button(this).apply {
                setText(res); isAllCaps = false; setTextColor(accent)
                backgroundTintList = ColorStateList.valueOf(Color.rgb(231,241,248))
                setOnClickListener { action() }
            })
        }
        label(R.string.app_name).apply {
            textSize = 28f; setTextColor(ink); setTypeface(typeface,Typeface.BOLD)
        }
        label(R.string.intro)
        group(R.string.section_server)
        label(R.string.url_label)
        url = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
            setSingleLine(true); hint = "https://display.example.org/"; setText(config.url)
            imeOptions = EditorInfo.IME_ACTION_DONE
            setTextColor(ink)
            setOnEditorActionListener { _, action, _ ->
                if (action == EditorInfo.IME_ACTION_DONE) { saveAndDismissKeyboard(); true } else false
            }
        }
        section.addView(url)
        group(R.string.section_screen)
        brightnessLabel = label(R.string.brightness)
        brightness = SeekBar(this).apply { max = 99; progress = config.brightness - 1 }
        section.addView(brightness)
        fun updateBrightness() { brightnessLabel.text = getString(R.string.brightness_value, brightness.progress + 1) }
        brightness.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, user: Boolean) = updateBrightness()
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })
        updateBrightness()
        interactive = Switch(this).apply { setText(R.string.interactive); isChecked = config.interactive }
        section.addView(interactive)
        pixelShift = Switch(this).apply { setText(R.string.pixel_shift); isChecked = config.pixelShift }
        section.addView(pixelShift)
        label(R.string.pixel_shift_info)
        group(R.string.render_heading)
        kiosk = Switch(this).apply { setText(R.string.kiosk_mode); isChecked = config.kiosk }
        section.addView(kiosk)
        rotate = Switch(this).apply { setText(R.string.rotate_mode); isChecked = config.rotate; isEnabled = kiosk.isChecked }
        section.addView(rotate)
        desktop = Switch(this).apply { setText(R.string.desktop_mode); isChecked = config.desktop }
        section.addView(desktop)
        kiosk.setOnCheckedChangeListener { _, checked -> rotate.isEnabled = checked }
        label(R.string.render_info)
        val zoomLabel = label(R.string.zoom_label)
        zoom = SeekBar(this).apply { max = 8; progress = (config.zoom - 80) / 5 }
        section.addView(zoom)
        fun updateZoom() { zoomLabel.text = getString(R.string.zoom_value, 80 + zoom.progress * 5) }
        zoom.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, user: Boolean) = updateZoom()
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })
        updateZoom()
        label(R.string.zoom_info)
        group(R.string.section_media)
        autoplay = Switch(this).apply { setText(R.string.media_autoplay); isChecked = config.autoplay }
        section.addView(autoplay)
        manageVolume = Switch(this).apply { setText(R.string.manage_volume); isChecked = config.manageVolume }
        section.addView(manageVolume)
        val mediaLabel = label(R.string.media_volume)
        mediaVolume = SeekBar(this).apply { max = 100; progress = config.mediaVolume; isEnabled = manageVolume.isChecked }
        section.addView(mediaVolume)
        fun updateMedia() { mediaLabel.text = getString(R.string.media_volume_value,mediaVolume.progress) }
        mediaVolume.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, user: Boolean) = updateMedia()
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })
        updateMedia()
        restoreVolume = Switch(this).apply { setText(R.string.restore_volume); isChecked = config.restoreVolume; isEnabled = manageVolume.isChecked }
        section.addView(restoreVolume)
        manageVolume.setOnCheckedChangeListener { _, checked -> mediaVolume.isEnabled = checked; restoreVolume.isEnabled = checked }
        volumeKeys = Switch(this).apply { setText(R.string.volume_keys); isChecked = config.volumeKeys }
        section.addView(volumeKeys)
        label(R.string.media_info)
        if (Build.VERSION.SDK_INT >= 26) {
            val pkg = WebView.getCurrentWebViewPackage()
            label(R.string.webview_version).text = getString(R.string.webview_version, pkg?.versionName ?: "—")
        }
        group(R.string.section_security)
        label(R.string.cert_explanation)
        certStatus = label(R.string.cert_none)
        refreshCert()
        button(R.string.cert_choose) {
            if (save()) {
                val origin = config.origin
                if (origin == null || origin.scheme != "https") {
                    Toast.makeText(this, R.string.cert_https, Toast.LENGTH_LONG).show()
                } else {
                    KeyChain.choosePrivateKeyAlias(this, { alias ->
                        runOnUiThread {
                            if (alias != null && config.origin == origin) {
                                config.setAlias(alias)
                                WebView.clearClientCertPreferences { refreshCert() }
                            }
                        }
                    }, null, null, origin.host, origin.port, config.alias)
                }
            }
        }
        button(R.string.cert_clear) {
            config.setAlias(null); WebView.clearClientCertPreferences { refreshCert() }
        }
        button(R.string.connection_test) {
            if (save()) startActivity(Intent(this, ConnectionTestActivity::class.java))
        }
        group(R.string.section_android)
        button(R.string.system_settings) {
            if (save()) {
                try { startActivity(Intent(Settings.ACTION_DREAM_SETTINGS)) }
                catch (_: Exception) { Toast.makeText(this, R.string.system_manual, Toast.LENGTH_LONG).show() }
            }
        }
        label(R.string.system_manual)
        section = root
        label(R.string.app_version)
        val footer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(238,247,252))
            setPadding(dp(18),dp(6),dp(18),dp(8))
            elevation = dp(4).toFloat()
        }
        footer.addView(Button(this).apply {
            setText(R.string.save); isAllCaps = false; setTextColor(Color.WHITE)
            textSize = 16f; minHeight = dp(48)
            background = rounded(accent,12)
            setOnClickListener { saveAndDismissKeyboard() }
        },LinearLayout.LayoutParams(-1,-2))
        shell.addView(footer,LinearLayout.LayoutParams(-1,-2))
        setContentView(shell)
        shell.requestFocus()
        shell.requestApplyInsets()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()

    private fun saveAndDismissKeyboard() {
        if (save()) {
            (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager)
                .hideSoftInputFromWindow(url.windowToken,0)
            url.clearFocus()
            Toast.makeText(this,R.string.saved,Toast.LENGTH_SHORT).show()
        } else {
            url.requestFocus()
        }
    }

    override fun onResume() {
        super.onResume()
        if (::certStatus.isInitialized) refreshCert()
    }

    private fun save(): Boolean {
        val value = url.text.toString().trim()
        val origin = Origin.parse(value)
        if (origin == null) { url.error = getString(R.string.invalid_url); return false }
        val changed = config.origin != origin
        config.save(value, brightness.progress + 1, interactive.isChecked, pixelShift.isChecked,
            kiosk.isChecked, rotate.isChecked, desktop.isChecked, 80 + zoom.progress * 5)
        config.saveMedia(autoplay.isChecked,manageVolume.isChecked,mediaVolume.progress,restoreVolume.isChecked,volumeKeys.isChecked)
        if (changed) WebView.clearClientCertPreferences { refreshCert() }
        refreshCert()
        return true
    }

    private fun refreshCert() {
        certStatus.text = config.alias?.let { getString(R.string.cert_selected, it) } ?: getString(R.string.cert_none)
    }
}
