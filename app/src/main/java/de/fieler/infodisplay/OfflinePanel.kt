package de.fieler.infodisplay

import android.content.Context
import android.graphics.Color
import android.text.TextUtils
import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import java.text.DateFormat
import java.util.Date

internal class OfflinePanel(context: Context) : LinearLayout(context) {
    private val clock: TextView
    private val date: TextView
    private val headline: TextView
    private val host: TextView
    private val detail: TextView
    private val countdown: TextView
    init {
        orientation = VERTICAL
        gravity = Gravity.CENTER
        setBackgroundColor(Color.BLACK)
        val pad = (12 * resources.displayMetrics.density).toInt()
        setPadding(pad,pad,pad,pad)
        fun line(size: Float, color: Int) = TextView(context).apply {
            textSize = size; setTextColor(color); gravity = Gravity.CENTER
            maxLines = 2; ellipsize = TextUtils.TruncateAt.END
            this@OfflinePanel.addView(this, LayoutParams(-1,-2))
        }
        val blue = Color.rgb(96,165,250)
        val muted = Color.rgb(148,163,184)
        addView(ImageView(context).apply {
            setImageResource(R.drawable.display_icon)
            contentDescription = context.getString(R.string.app_name)
        }, LayoutParams(pad*4,pad*4))
        clock = line(32f, Color.rgb(226,232,240))
        date = line(14f, muted)
        headline = line(18f, blue)
        host = line(13f, muted)
        detail = line(13f, muted)
        countdown = line(15f, blue)
    }
    fun update(reason: Int, target: String, seconds: Int?, loading: Boolean) {
        val now = Date()
        clock.text = DateFormat.getTimeInstance(DateFormat.SHORT).format(now)
        date.text = DateFormat.getDateInstance(DateFormat.LONG).format(now)
        headline.setText(if (loading) R.string.loading_title else R.string.offline_title)
        host.text = target
        detail.setText(reason)
        countdown.text = if (seconds != null) context.getString(R.string.retry_countdown,seconds) else ""
    }
}
