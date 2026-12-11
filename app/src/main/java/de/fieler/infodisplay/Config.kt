package de.fieler.infodisplay

import android.content.Context
import java.net.URI
import java.util.Locale

internal data class Origin(val scheme: String, val host: String, val port: Int) {
    companion object {
        fun parse(value: String): Origin? = try {
            val u = URI(value.trim())
            val scheme = u.scheme?.lowercase(Locale.ROOT)
            val host = u.host?.lowercase(Locale.ROOT)
            if (scheme !in listOf("http", "https") || host.isNullOrEmpty() || u.rawUserInfo != null ||
                (u.port != -1 && u.port !in 1..65535)) null
            else Origin(scheme!!, host, if (u.port == -1) if (scheme == "https") 443 else 80 else u.port)
        } catch (_: Exception) { null }
    }
}

internal class Config(context: Context) {
    val prefs = context.getSharedPreferences("display", Context.MODE_PRIVATE)
    val url get() = prefs.getString("url", "") ?: ""
    val origin get() = Origin.parse(url)
    val alias get() = prefs.getString("alias", null)
    val brightness get() = prefs.getInt("brightness", 25).coerceIn(1,100)
    val interactive get() = prefs.getBoolean("interactive", false)
    val pixelShift get() = prefs.getBoolean("pixel_shift", true)
    val kiosk get() = prefs.getBoolean("kiosk", true)
    val rotate get() = prefs.getBoolean("rotate", true)
    val desktop get() = prefs.getBoolean("desktop", false)
    val zoom get() = prefs.getInt("zoom", 100).coerceIn(80,120)
    fun save(url: String, brightness: Int, interactive: Boolean, pixelShift: Boolean,
             kiosk: Boolean, rotate: Boolean, desktop: Boolean, zoom: Int) {
        val edit = prefs.edit().putString("url", url).putInt("brightness", brightness).putBoolean("interactive", interactive).putBoolean("pixel_shift", pixelShift)
            .putBoolean("kiosk", kiosk).putBoolean("rotate", rotate)
            .putBoolean("desktop", desktop).putInt("zoom", zoom)
        if (Origin.parse(url) != origin) edit.remove("alias")
        edit.apply()
    }
    fun setAlias(alias: String?) { prefs.edit().putString("alias", alias).apply() }
}

/** Add the standard display path only when the user explicitly requests it.
 * Preserve the raw query and fragment (including display keys). Never rewrite a custom path.
 */
internal fun standardDisplayUrl(value: String): String? {
    val input = value.trim()
    if (Origin.parse(input) == null) return null
    val uri = URI(input)
    if (!uri.rawPath.isNullOrEmpty() && uri.rawPath != "/") return input
    return uri.scheme + "://" + uri.rawAuthority + "/infodisplay/" +
        (uri.rawQuery?.let { "?" + it } ?: "") +
        (uri.rawFragment?.let { "#" + it } ?: "")
}
