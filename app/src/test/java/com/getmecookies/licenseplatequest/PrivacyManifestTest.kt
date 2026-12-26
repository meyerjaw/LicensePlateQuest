package com.getmecookies.licenseplatequest

import android.content.Context
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Children use this app, so it must not gain advertising permissions or switch on collection for
 * advertising (SPEC §9). Libraries can add permissions silently; if this fails, find out which
 * dependency did it before changing the list.
 */
@RunWith(RobolectricTestRunner::class)
class PrivacyManifestTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun appRequestsOnlyTheExpectedPermissions() {
        val requested = context.packageManager
            .getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
            .requestedPermissions.orEmpty().toSortedSet()

        val expected = sortedSetOf(
            "android.permission.POST_NOTIFICATIONS", // trip reminders
            "android.permission.INTERNET", // Firebase Analytics
            "android.permission.ACCESS_NETWORK_STATE", // Firebase Analytics and WorkManager
            "android.permission.WAKE_LOCK", // Firebase Analytics and WorkManager
            "android.permission.FOREGROUND_SERVICE", // WorkManager
            "android.permission.RECEIVE_BOOT_COMPLETED", // WorkManager
            // Added by AndroidX; private to this app.
            "${context.packageName}.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
        )
        assertEquals(expected, requested)
    }

    @Test
    fun analyticsCollectsNothingByDefault_andNothingForAdvertising() {
        val metaData = context.packageManager
            .getApplicationInfo(context.packageName, PackageManager.GET_META_DATA).metaData

        listOf(
            "firebase_analytics_collection_enabled",
            "google_analytics_adid_collection_enabled",
            "google_analytics_default_allow_ad_storage",
            "google_analytics_default_allow_ad_user_data",
            "google_analytics_default_allow_ad_personalization_signals",
        ).forEach { key ->
            assertTrue("$key must be set", metaData != null && metaData.containsKey(key))
            assertFalse("$key must be off", metaData.getBoolean(key, true))
        }
    }

    /** Unit tests run against the debug build. */
    @Test
    fun debugBuildsDoNotSendAnalytics() {
        assertFalse(BuildConfig.SEND_ANALYTICS)
    }
}
