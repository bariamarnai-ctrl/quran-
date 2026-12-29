package com.example.core

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.BuildConfig
import com.example.R

/**
 * Centralized official branding constants and Compose resource accessors.
 * Use these everywhere instead of scattering hardcoded branding strings.
 */
object AppBranding {
    const val OFFICIAL_APP_NAME = "AL-QURAN DIGITAL"
    const val BRAND_NAME = "IQRAFUL"
    const val POWERED_BY_TEXT = "Powered by IQRAFUL"
    const val DEVELOPER_NAME = "MD Arif Bin Younus"
    const val DEVELOPER_LABEL = "Developer: MD Arif Bin Younus"

    val versionName: String
        get() = BuildConfig.VERSION_NAME

    @Composable
    fun officialAppName(): String = stringResource(R.string.official_app_name)

    @Composable
    fun brandName(): String = stringResource(R.string.brand_name)

    @Composable
    fun poweredByText(): String = stringResource(R.string.powered_by_brand)

    @Composable
    fun developerName(): String = stringResource(R.string.developer_name)

    @Composable
    fun developerLabel(): String = stringResource(R.string.developer_label)

    @Composable
    fun versionLabel(): String = stringResource(R.string.about_version_format, versionName)
}
