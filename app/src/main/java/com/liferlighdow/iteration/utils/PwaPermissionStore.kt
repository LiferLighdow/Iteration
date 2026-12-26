package com.liferlighdow.iteration.utils

import android.content.Context
import android.net.Uri

enum class PwaPermissionType(val key: String) {
    CAMERA("camera"),
    MICROPHONE("microphone"),
    LOCATION("location")
}

object PwaPermissionStore {
    private const val PREFS_NAME = "pwa_permissions"

    fun normalizeUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return ""
        val withScheme = if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
            "https://$trimmed"
        } else {
            trimmed
        }
        return try {
            val uri = Uri.parse(withScheme)
            val host = uri.host?.lowercase()
            if (!host.isNullOrBlank()) {
                val portPart = if (uri.port != -1 && uri.port != 80 && uri.port != 443) ":${uri.port}" else ""
                "${uri.scheme?.lowercase() ?: "https"}://$host$portPart"
            } else {
                withScheme.lowercase()
            }
        } catch (_: Exception) {
            withScheme.lowercase()
        }
    }

    private fun prefKey(url: String, type: PwaPermissionType): String {
        return "${normalizeUrl(url)}::${type.key}"
    }

    fun isAllowed(context: Context, url: String, type: PwaPermissionType): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(prefKey(url, type), false)
    }

    fun setAllowed(context: Context, url: String, type: PwaPermissionType, allowed: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(prefKey(url, type), allowed).apply()
    }
}
