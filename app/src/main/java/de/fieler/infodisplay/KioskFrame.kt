package de.fieler.infodisplay

import android.content.Context
import android.view.View
import android.widget.FrameLayout
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * A real large WebView layout surface, not a CSS transform of a mobile page.
 * Android lays the child out at desktop CSS-pixel size (density adjusted).
 * The final native transform fits the whole canvas without changing its layout.
 */
internal class KioskFrame(context: Context, private val config: Config) : FrameLayout(context) {
    var browser: View? = null
    var overlay: View? = null
    private var turned = false
    private var canvasWidth = 0
    private var canvasHeight = 0
    init { clipChildren = true; clipToPadding = true }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = MeasureSpec.getSize(widthMeasureSpec)
        val h = MeasureSpec.getSize(heightMeasureSpec)
        setMeasuredDimension(w,h)
        turned = config.kiosk && config.rotate && h > w
        val density = resources.displayMetrics.density
        canvasWidth = if (config.kiosk) (1920 * density).roundToInt() else w
        canvasHeight = if (config.kiosk) (1080 * density).roundToInt() else h
        fun exact(size: Int) = MeasureSpec.makeMeasureSpec(size.coerceAtLeast(1), MeasureSpec.EXACTLY)
        browser?.measure(exact(canvasWidth), exact(canvasHeight))
        // Keep the native status UI readable at device density, including in rotated mode.
        overlay?.measure(exact(if (turned) h else w), exact(if (turned) w else h))
    }
    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        val w = r-l
        val h = b-t
        fun center(v: View, vw: Int, vh: Int, factor: Float) {
            val x = (w-vw)/2
            val y = (h-vh)/2
            v.layout(x,y,x+vw,y+vh)
            v.pivotX = vw/2f; v.pivotY = vh/2f
            v.rotation = if (turned) 90f else 0f
            v.scaleX = factor; v.scaleY = factor
        }
        val fit = if (config.kiosk && canvasWidth > 0 && canvasHeight > 0) {
            min((if (turned) h else w).toFloat()/canvasWidth,
                (if (turned) w else h).toFloat()/canvasHeight)
        } else 1f
        browser?.let { center(it,canvasWidth,canvasHeight,fit * config.zoom / 100f) }
        overlay?.let { center(it,if (turned) h else w,if (turned) w else h,1f) }
    }
}
