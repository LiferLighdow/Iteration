package com.liferlighdow.iteration.utils

import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.core.content.edit

private const val PREF_ALLOW_PHONE_LANDSCAPE = "allow_phone_landscape"
private const val PREF_DRAWER_ROUNDED = "drawer_rounded_card"

/**
 * 讀取手機直向 App Drawer 是否使用圓角浮動卡片樣式（預設關閉＝全螢幕）。
 */
fun Context.isDrawerRounded(): Boolean {
    return getSharedPreferences("launcher_prefs", Context.MODE_PRIVATE)
        .getBoolean(PREF_DRAWER_ROUNDED, false)
}

/**
 * 儲存手機直向 App Drawer 是否使用圓角浮動卡片樣式。
 */
fun Context.setDrawerRounded(enabled: Boolean) {
    getSharedPreferences("launcher_prefs", Context.MODE_PRIVATE)
        .edit { putBoolean(PREF_DRAWER_ROUNDED, enabled) }
}

/**
 * 判斷目前裝置是否為平板（短邊寬度 >= 600dp）。
 */
fun Context.isTablet(): Boolean {
    return resources.configuration.smallestScreenWidthDp >= 600
}

/**
 * 讀取是否允許手機橫向模式（測試功能，預設關閉）。
 */
fun Context.isPhoneLandscapeAllowed(): Boolean {
    return getSharedPreferences("launcher_prefs", Context.MODE_PRIVATE)
        .getBoolean(PREF_ALLOW_PHONE_LANDSCAPE, false)
}

/**
 * 儲存是否允許手機橫向模式（測試功能）。
 */
fun Context.setPhoneLandscapeAllowed(enabled: Boolean) {
    getSharedPreferences("launcher_prefs", Context.MODE_PRIVATE)
        .edit { putBoolean(PREF_ALLOW_PHONE_LANDSCAPE, enabled) }
}

/**
 * 套用裝置方向策略：平板或已開啟測試開關的手機允許自由旋轉，否則鎖定直向。
 */
fun Activity.applyOrientationPolicy() {
    requestedOrientation = when {
        isTablet() -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        isPhoneLandscapeAllowed() -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        else -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
    }
}

/**
 * 在 Compose 中判斷目前是否為平板（短邊寬度 >= 600dp）。
 */
@Composable
fun isTabletDevice(): Boolean {
    return LocalConfiguration.current.smallestScreenWidthDp >= 600
}

/**
 * 在 Compose 中判斷目前是否為橫向螢幕。
 */
@Composable
fun isLandscapeOrientation(): Boolean {
    return LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
}
