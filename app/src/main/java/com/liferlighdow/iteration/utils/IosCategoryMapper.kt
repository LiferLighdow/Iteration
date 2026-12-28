package com.liferlighdow.iteration.utils

import android.content.Context
import android.content.pm.ApplicationInfo
import android.os.Build
import com.liferlighdow.iteration.R

object IosCategoryMapper {

    // 12 大 iOS 官方經典分類名稱定義 (預設語系/key)
    const val CAT_SUGGESTIONS = "Suggestions"
    const val CAT_RECENTLY_ADDED = "Recently Added"
    const val CAT_SOCIAL = "Social"
    const val CAT_ENTERTAINMENT = "Entertainment"
    const val CAT_PRODUCTIVITY = "Productivity & Finance"
    const val CAT_UTILITIES = "Utilities"
    const val CAT_GAMES = "Games"
    const val CAT_CREATIVITY = "Creativity"
    const val CAT_INFO_READING = "Information & Reading"
    const val CAT_HEALTH = "Health & Fitness"
    const val CAT_SHOPPING = "Shopping & Food"
    const val CAT_TRAVEL = "Travel"
    const val CAT_EDUCATION = "Education"
    const val CAT_OTHER = "Other"
    const val CAT_PWA_APPS = "PWA Apps"

    fun getCategoryDisplayName(context: Context, key: String): String {
        return try {
            when (key) {
                CAT_SUGGESTIONS -> context.getString(R.string.category_suggestions)
                CAT_RECENTLY_ADDED -> context.getString(R.string.category_recently_added)
                CAT_SOCIAL -> context.getString(R.string.category_social)
                CAT_ENTERTAINMENT -> context.getString(R.string.category_entertainment)
                CAT_PRODUCTIVITY -> context.getString(R.string.category_productivity)
                CAT_UTILITIES -> context.getString(R.string.category_utilities)
                CAT_GAMES -> context.getString(R.string.category_games)
                CAT_CREATIVITY -> context.getString(R.string.category_creativity)
                CAT_INFO_READING -> context.getString(R.string.category_info_reading)
                CAT_HEALTH -> context.getString(R.string.category_health)
                CAT_SHOPPING -> context.getString(R.string.category_shopping)
                CAT_TRAVEL -> context.getString(R.string.category_travel)
                CAT_EDUCATION -> context.getString(R.string.category_education)
                CAT_OTHER -> context.getString(R.string.category_other)
                CAT_PWA_APPS -> context.getString(R.string.category_pwa_apps)
                "Hidden Apps" -> context.getString(R.string.settings_hide_apps)
                else -> key
            }
        } catch (e: Exception) {
            key
        }
    }

    /**
     * 根據 ApplicationInfo 與 Package Name 自動映射至 12 大 iOS 類別之一
     */
    fun mapToIosCategory(appInfo: ApplicationInfo?, packageName: String, appLabel: String): String {
        val pkg = packageName.lowercase()
        val label = appLabel.lowercase()

        val keywordMatch = matchByKeyword(pkg, label)
        if (keywordMatch != null) return keywordMatch

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && appInfo != null) {
            when (appInfo.category) {
                ApplicationInfo.CATEGORY_GAME -> return CAT_GAMES
                ApplicationInfo.CATEGORY_AUDIO, ApplicationInfo.CATEGORY_VIDEO, ApplicationInfo.CATEGORY_IMAGE -> return CAT_ENTERTAINMENT
                ApplicationInfo.CATEGORY_SOCIAL -> return CAT_SOCIAL
                ApplicationInfo.CATEGORY_NEWS -> return CAT_INFO_READING
                ApplicationInfo.CATEGORY_MAPS -> return CAT_TRAVEL
                ApplicationInfo.CATEGORY_PRODUCTIVITY -> return CAT_PRODUCTIVITY
                ApplicationInfo.CATEGORY_ACCESSIBILITY -> return CAT_UTILITIES
            }
        }

        return CAT_OTHER
    }

    private fun matchByKeyword(pkg: String, label: String): String? {
        val text = "$pkg $label"

        return when {
            text.containsAny("social", "chat", "messag", "line", "telegram", "instagram", "facebook", "whatsapp", "twitter", "wechat", "qq", "discord", "signal", "meet", "teams", "zoom") -> CAT_SOCIAL
            text.containsAny("game", "play", "arcade", "puzzle", "rpg", "action", "casino", "racing", "sport_game") -> CAT_GAMES
            text.containsAny("video", "movie", "stream", "tv", "youtube", "netflix", "spotify", "music", "audio", "player", "podcast", "bilibili", "tiktok", "douyin", "hbo", "disney") -> CAT_ENTERTAINMENT
            text.containsAny("shop", "store", "buy", "mall", "market", "food", "eat", "eats", "delivery", "restaurant", "amazon", "shopee", "uber", "foodpanda", "coupang", "taobao") -> CAT_SHOPPING
            text.containsAny("travel", "map", "navi", "gps", "flight", "hotel", "booking", "trip", "bus", "train", "metro", "subway", "uber", "grab", "taxi", "airbnb") -> CAT_TRAVEL
            text.containsAny("bank", "pay", "money", "wallet", "finance", "stock", "crypto", "office", "doc", "pdf", "sheet", "note", "task", "mail", "drive", "cloud", "scan", "vault") -> CAT_PRODUCTIVITY
            text.containsAny("photo", "camera", "draw", "paint", "edit", "filter", "album", "gallery", "canvas", "design", "garageband", "lightroom", "photoshop", "capcut", "snapseed") -> CAT_CREATIVITY
            text.containsAny("health", "fit", "run", "walk", "step", "sleep", "doctor", "medical", "gym", "workout", "period", "calor") -> CAT_HEALTH
            text.containsAny("news", "read", "book", "comic", "manga", "dict", "weather", "wiki", "kindle", "medium", "reddit") -> CAT_INFO_READING
            text.containsAny("edu", "learn", "school", "class", "course", "english", "study", "duolingo", "course") -> CAT_EDUCATION
            text.containsAny("tool", "util", "setting", "system", "file", "clean", "calc", "clock", "timer", "alarm", "vpn", "browser", "chrome", "firefox", "edge", "launcher") -> CAT_UTILITIES
            else -> null
        }
    }

    private fun String.containsAny(vararg keywords: String): Boolean {
        return keywords.any { this.contains(it) }
    }
}
