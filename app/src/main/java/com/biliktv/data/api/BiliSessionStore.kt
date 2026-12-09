package com.biliktv.data.api

import android.content.Context
import android.content.SharedPreferences
import com.biliktv.data.model.FolderSourceType

class BiliSessionStore(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("biliktv_session", Context.MODE_PRIVATE)

    fun saveCookies(cookies: Map<String, String>, refreshToken: String? = null) {
        val editor = prefs.edit()
        val existing = getCookies().toMutableMap()
        existing.putAll(cookies)
        val serialized = existing.entries.joinToString(";") { "${it.key}=${it.value}" }
        editor.putString(KEY_COOKIES, serialized)
        if (!refreshToken.isNullOrBlank()) {
            editor.putString(KEY_REFRESH_TOKEN, refreshToken)
        }
        editor.apply()
    }

    fun getCookies(): Map<String, String> {
        val raw = prefs.getString(KEY_COOKIES, "") ?: ""
        if (raw.isBlank()) return emptyMap()
        val map = LinkedHashMap<String, String>()
        raw.split(';').forEach { entry ->
            val idx = entry.indexOf('=')
            if (idx > 0) {
                val key = entry.substring(0, idx).trim()
                val value = entry.substring(idx + 1).trim()
                if (key.isNotEmpty()) {
                    map[key] = value
                }
            }
        }
        return map
    }

    fun getCookieHeader(): String {
        return getCookies().entries.joinToString("; ") { "${it.key}=${it.value}" }
    }

    fun hasSessData(): Boolean = !getCookies()["SESSDATA"].isNullOrBlank()

    fun saveBuvid(buvid3: String, buvid4: String) {
        val map = mutableMapOf<String, String>()
        if (buvid3.isNotBlank()) map["buvid3"] = buvid3
        if (buvid4.isNotBlank()) map["buvid4"] = buvid4
        if (map.isNotEmpty()) {
            saveCookies(map)
        }
    }

    fun saveLastFolder(folderId: Long, folderTitle: String, sourceType: FolderSourceType) {
        prefs.edit()
            .putLong(KEY_LAST_FOLDER_ID, folderId)
            .putString(KEY_LAST_FOLDER_TITLE, folderTitle)
            .putInt(KEY_LAST_FOLDER_TYPE, sourceType.code)
            .apply()
    }

    fun getLastFolder(): Triple<Long, String, FolderSourceType>? {
        val id = prefs.getLong(KEY_LAST_FOLDER_ID, -1L)
        if (id <= 0L) return null
        val title = prefs.getString(KEY_LAST_FOLDER_TITLE, "") ?: ""
        val typeCode = prefs.getInt(KEY_LAST_FOLDER_TYPE, FolderSourceType.FAVORITE.code)
        val type = if (typeCode == FolderSourceType.SEASON.code) {
            FolderSourceType.SEASON
        } else {
            FolderSourceType.FAVORITE
        }
        return Triple(id, title, type)
    }

    fun clearLastFolder() {
        prefs.edit()
            .remove(KEY_LAST_FOLDER_ID)
            .remove(KEY_LAST_FOLDER_TITLE)
            .remove(KEY_LAST_FOLDER_TYPE)
            .apply()
    }

    fun clearSession() {
        prefs.edit()
            .remove(KEY_COOKIES)
            .remove(KEY_REFRESH_TOKEN)
            .remove(KEY_LAST_FOLDER_ID)
            .remove(KEY_LAST_FOLDER_TITLE)
            .remove(KEY_LAST_FOLDER_TYPE)
            .apply()
    }

    fun isUpdateProxyEnabled(): Boolean =
        prefs.getBoolean(KEY_UPDATE_PROXY_ENABLED, true)

    fun setUpdateProxyEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_UPDATE_PROXY_ENABLED, enabled).apply()
    }

    fun getUpdateProxyAddress(): String =
        prefs.getString(KEY_UPDATE_PROXY_ADDRESS, DEFAULT_UPDATE_PROXY)?.takeIf { it.isNotBlank() }
            ?: DEFAULT_UPDATE_PROXY

    fun setUpdateProxyAddress(address: String) {
        prefs.edit().putString(KEY_UPDATE_PROXY_ADDRESS, address.trim()).apply()
    }

    companion object {
        const val DEFAULT_UPDATE_PROXY = "192.168.1.13:7890"
        private const val KEY_COOKIES = "cookies"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_LAST_FOLDER_ID = "last_folder_id"
        private const val KEY_LAST_FOLDER_TITLE = "last_folder_title"
        private const val KEY_LAST_FOLDER_TYPE = "last_folder_type"
        private const val KEY_UPDATE_PROXY_ENABLED = "update_proxy_enabled"
        private const val KEY_UPDATE_PROXY_ADDRESS = "update_proxy_address"
    }
}
