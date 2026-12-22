package com.getmecookies.licenseplatequest

import android.content.Context
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * The app is for families with children, so it must not gain advertising or internet permissions
 * (SPEC §9). Libraries can add permissions silently, so this lists every one the built app may have.
 * If it fails, find out which dependency added the permission before allowing it here.
 */
@RunWith(RobolectricTestRunner::class)
class PermissionsTest {

    @Test
    fun appRequestsOnlyTheExpectedPermissions() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val requested = context.packageManager
            .getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
            .requestedPermissions.orEmpty().toSortedSet()

        val expected = sortedSetOf(
            "android.permission.POST_NOTIFICATIONS", // trip reminders
            // Added by WorkManager, which schedules the reminders and widget updates.
            "android.permission.ACCESS_NETWORK_STATE",
            "android.permission.FOREGROUND_SERVICE",
            "android.permission.RECEIVE_BOOT_COMPLETED",
            "android.permission.WAKE_LOCK",
            // Added by AndroidX; private to this app.
            "${context.packageName}.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
        )
        assertEquals(expected, requested)
    }
}
