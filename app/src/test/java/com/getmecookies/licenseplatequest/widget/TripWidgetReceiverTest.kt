package com.getmecookies.licenseplatequest.widget

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.getmecookies.licenseplatequest.domain.FakeAnalytics
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TripWidgetReceiverTest {

    @Test
    fun placingTheFirstWidget_logsWidgetAdded() {
        val analytics = FakeAnalytics()
        val receiver = TripWidgetReceiver().apply { analyticsFrom = { analytics } }

        receiver.onEnabled(ApplicationProvider.getApplicationContext<Context>())

        assertEquals(listOf(FakeAnalytics.Record("widget_added", emptyMap())), analytics.events)
    }
}
