package com.liferlighdow.iteration.data

import kotlinx.serialization.Serializable

@Serializable
enum class AppCollectionMode {
    NONE,           // 無（標準模式）：所有 App 皆在桌面，不啟用額外頁面或抽屜
    APP_LIBRARY,    // 應用程式庫（iOS 風格）：桌面最右頁的 App Library
    APP_DRAWER      // 應用程式抽屜（HyperOS / 原生風格）：上滑開啟垂直捲動清單
}
