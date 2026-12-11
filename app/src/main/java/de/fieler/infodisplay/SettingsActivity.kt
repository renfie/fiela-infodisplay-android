package de.fieler.infodisplay

import android.app.Activity
import android.content.Intent
import android.graphics.Color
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

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        config = Config(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val p = (20 * resources.displayMetrics.density).toInt()
            setPadding(p,p,p,p)
            setBackgroundColor(Color.rgb(17,24,39))
        }
        fun label(res: Int) = TextView(this).apply { setText(res); textSize = 16f; root.addView(this) }
        fun button(res: Int, action: () -> Unit) {
            root.addView(Button(this).apply { setText(res); setOnClickListener { action() } })
        }
        label(R.string.app_name).textSize = 28f
        label(R.string.intro)
        label(R.string.url_label)
        url = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
            setSingleLine(true); hint = "https://display.example.org/infodisplay/"; setText(config.url)
        }
        root.addView(url)
        label(R.string.url_explanation)
        button(R.string.standard_path) {
            val result = standardDisplayUrl(url.text.toString())
            if (result == null) url.error = getString(R.string.invalid_url)
            else { url.setText(result); url.setSelection(result.length) }
        }
        brightnessLabel = label(R.string.brightness)
        brightness = SeekBar(this).apply { max = 99; progress = config.brightness - 1 }
        root.addView(brightness)
        fun updateBrightness() { brightnessLabel.text = getString(R.string.brightness_value, brightness.progress + 1) }
        brightness.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, user: Boolean) = updateBrightness()
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })
        updateBrightness()
        interactive = Switch(this).apply { setText(R.string.interactive); isChecked = config.interactive }
        root.addView(interactive)
        pixelShift = Switch(this).apply { setText(R.string.pixel_shift); isChecked = config.pixelShift }
        root.addView(pixelShift)
        label(R.string.pixel_shift_info)
        label(R.string.render_heading).textSize = 20f
        kiosk = Switch(this).apply { setText(R.string.kiosk_mode); isChecked = config.kiosk }
        root.addView(kiosk)
        rotate = Switch(this).apply { setText(R.string.rotate_mode); isChecked = config.rotate; isEnabled = kiosk.isChecked }
        root.addView(rotate)
        desktop = Switch(this).apply { setText(R.string.desktop_mode); isChecked = config.desktop }
        root.addView(desktop)
        kiosk.setOnCheckedChangeListener { _, checked -> rotate.isEnabled = checked }
        label(R.string.render_info)
        val zoomLabel = label(R.string.zoom_label)
        zoom = SeekBar(this).apply { max = 8; progress = (config.zoom - 80) / 5 }
        root.addView(zoom)
        fun updateZoom() { zoomLabel.text = getString(R.string.zoom_value, 80 + zoom.progress * 5) }
        zoom.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, user: Boolean) = updateZoom()
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })
        updateZoom()
        label(R.string.zoom_info)
        button(R.string.save) { if (save()) Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show() }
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
        button(R.string.system_settings) {
            if (save()) {
                try { startActivity(Intent(Settings.ACTION_DREAM_SETTINGS)) }
                catch (_: Exception) { Toast.makeText(this, R.string.system_manual, Toast.LENGTH_LONG).show() }
            }
        }
        label(R.string.system_manual)
        label(R.string.app_version)
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun save(): Boolean {
        val value = url.text.toString().trim()
        val origin = Origin.parse(value)
        if (origin == null) { url.error = getString(R.string.invalid_url); return false }
        val changed = config.origin != origin
        config.save(value, brightness.progress + 1, interactive.isChecked, pixelShift.isChecked,
            kiosk.isChecked, rotate.isChecked, desktop.isChecked, 80 + zoom.progress * 5)
        if (changed) WebView.clearClientCertPreferences { refreshCert() }
        refreshCert()
        return true
    }

    private fun refreshCert() {
        certStatus.text = config.alias?.let { getString(R.string.cert_selected, it) } ?: getString(R.string.cert_none)
    }
}
