package com.getmecookies.licenseplatequest.widget

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import com.getmecookies.licenseplatequest.LicensePlateQuestApp
import com.getmecookies.licenseplatequest.domain.Analytics

/** Broadcast receiver that hosts the [TripWidget] on the home screen. */
class TripWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TripWidget()

    /** Where to log; replaced in tests. */
    internal var analyticsFrom: (Context) -> Analytics? = { context ->
        (context.applicationContext as? LicensePlateQuestApp)?.container?.analytics
    }

    /** Android calls this for the first widget placed, not for each extra copy or refresh. */
    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        analyticsFrom(context)?.event("widget_added")
    }
}
