package com.example

import com.example.core.AppBranding
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppBrandingTest {

    @Test
    fun officialBrandingStrings_matchExactSpellingAndCapitalization() {
        assertEquals("AL-QURAN DIGITAL", AppBranding.OFFICIAL_APP_NAME)
        assertEquals("IQRAFUL", AppBranding.BRAND_NAME)
        assertEquals("Powered by IQRAFUL", AppBranding.POWERED_BY_TEXT)
        assertEquals("MD Arif Bin Younus", AppBranding.DEVELOPER_NAME)
        assertEquals("Developer: MD Arif Bin Younus", AppBranding.DEVELOPER_LABEL)
        assertTrue(AppBranding.versionName.isNotBlank())
    }
}
