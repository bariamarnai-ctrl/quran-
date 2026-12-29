package com.example

import android.content.Context
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import com.example.core.AppBranding
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ReleaseReadinessTest {

    @Test
    fun packageIdentityAndVersioning_matchReleaseRequirements() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("com.aistudio.alqurandigital.kqzmpn", context.packageName)
        assertEquals("1.0.0", BuildConfig.VERSION_NAME)
        assertTrue(BuildConfig.VERSION_CODE >= 1)
        assertEquals("AL-QURAN DIGITAL", AppBranding.OFFICIAL_APP_NAME)
        assertEquals("IQRAFUL", AppBranding.BRAND_NAME)
        assertEquals("Powered by IQRAFUL", AppBranding.POWERED_BY_TEXT)
        assertEquals("MD Arif Bin Younus", AppBranding.DEVELOPER_NAME)
    }

    @Test
    fun launcherTitle_compliesWithGooglePlayPolicy() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val title = context.getString(R.string.app_name)
        assertTrue("Play title must be <= 30 chars, got: '$title' (${title.length})", title.length <= 30)
        assertFalse("Play title must not be ALL CAPS", title == title.uppercase())
        assertFalse("Play title must not contain promotional buzzwords", title.contains("free", ignoreCase = true) || title.contains("#1"))
    }

    @Test
    fun manifestPermissions_areMinimizedAndReceiverNotExported() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val pm = context.packageManager
        val pkgInfo = pm.getPackageInfo(
            context.packageName,
            PackageManager.GET_PERMISSIONS or PackageManager.GET_RECEIVERS
        )
        val perms = pkgInfo.requestedPermissions?.toSet().orEmpty()

        val prohibited = listOf(
            "android.permission.READ_EXTERNAL_STORAGE",
            "android.permission.WRITE_EXTERNAL_STORAGE",
            "android.permission.READ_MEDIA_IMAGES",
            "android.permission.READ_MEDIA_VIDEO",
            "android.permission.ACCESS_BACKGROUND_LOCATION",
            "android.permission.SCHEDULE_EXACT_ALARM",
            "android.permission.USE_EXACT_ALARM"
        )
        prohibited.forEach { p ->
            assertFalse("Disallowed/excessive permission declared: $p", p in perms)
        }

        val prayerReceiver = pkgInfo.receivers?.firstOrNull {
            it.name.endsWith("PrayerNotificationReceiver")
        }
        assertNotNull("PrayerNotificationReceiver must be registered", prayerReceiver)
        assertFalse("PrayerNotificationReceiver must not be exported", prayerReceiver!!.exported)
    }

    @Test
    fun websiteAndFirebaseConfig_haveExactBrandingAndNoFabricatedUrls() {
        val root = findProjectRoot()
        val indexHtml = File(root, "website/public/index.html").readText(Charsets.UTF_8)
        val privacyHtml = File(root, "website/public/privacy.html").readText(Charsets.UTF_8)
        val configJs = File(root, "website/public/config.js").readText(Charsets.UTF_8)
        val firebaseJson = File(root, "firebase.json").readText(Charsets.UTF_8)

        listOf(indexHtml, privacyHtml, configJs).forEach { content ->
            assertTrue(content.contains("AL-QURAN DIGITAL"))
            assertTrue(content.contains("Powered by IQRAFUL"))
            assertTrue(content.contains("MD Arif Bin Younus"))
            assertTrue(content.contains("com.aistudio.alqurandigital.kqzmpn"))
        }

        // Verify real owner repo link is set and unpublished APK fields are NOT fabricated
        assertTrue(configJs.contains("""apkDownloadUrl: """""))
        assertTrue(configJs.contains("""githubReleasesPageUrl: "https://github.com/bariamarnai-ctrl/myquran/releases""""))
        assertTrue(configJs.contains("""sha256: """""))
        assertFalse(configJs.contains("firebasestorage.googleapis.com"))
        assertTrue(indexHtml.contains("not yet published on or approved by Google Play"))
        assertTrue(firebaseJson.contains(""""public": "website/public""""))
        assertTrue(firebaseJson.contains("""**/*.apk"""))
        assertTrue(firebaseJson.contains("""**/*.aab"""))
    }

    private fun findProjectRoot(): File {
        var dir: File? = File(".").canonicalFile
        while (dir != null) {
            if (File(dir, "firebase.json").exists() && File(dir, "website/public/index.html").exists()) {
                return dir
            }
            dir = dir.parentFile
        }
        error("Could not locate project root containing firebase.json and website/public/index.html")
    }
}
