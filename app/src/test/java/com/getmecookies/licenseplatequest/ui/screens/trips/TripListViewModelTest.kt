package com.getmecookies.licenseplatequest.ui.screens.trips

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.getmecookies.licenseplatequest.data.local.AppDatabase
import com.getmecookies.licenseplatequest.data.repository.TripRepository
import com.getmecookies.licenseplatequest.domain.FakeAnalytics
import com.getmecookies.licenseplatequest.domain.model.TripStatus
import com.getmecookies.licenseplatequest.notifications.FakeReminderScheduler
import com.getmecookies.licenseplatequest.testutil.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TripListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun tappingATrip_logsItsStatus() {
        val db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext<Context>(),
            AppDatabase::class.java,
        ).allowMainThreadQueries().build()
        val analytics = FakeAnalytics()
        val vm = TripListViewModel(TripRepository(db, FakeReminderScheduler()), analytics)

        vm.onTripRowTapped(TripStatus.IN_PROGRESS)

        val expected = FakeAnalytics.Record("tap_trip_row", mapOf("status" to "in_progress"))
        assertEquals(listOf(expected), analytics.events)
        db.close()
    }
}
