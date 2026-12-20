package com.omniremote.app.update

import android.content.Context
import com.omniremote.app.BuildConfig

/** Persists the GitHub owner/repo used for update checks. */
class UpdateStore(context: Context) {

    private val prefs = context.getSharedPreferences("omniremote_update", Context.MODE_PRIVATE)

    var owner: String
        get() = prefs.getString(KEY_OWNER, null)?.takeIf { it.isNotBlank() } ?: BuildConfig.GITHUB_OWNER
        set(value) = prefs.edit().putString(KEY_OWNER, value.trim()).apply()

    var repo: String
        get() = prefs.getString(KEY_REPO, null)?.takeIf { it.isNotBlank() } ?: BuildConfig.GITHUB_REPO
        set(value) = prefs.edit().putString(KEY_REPO, value.trim()).apply()

    /** Last automatic update check, so relaunches do not hammer the unauthenticated API limit. */
    var lastCheckAt: Long
        get() = prefs.getLong(KEY_LAST_CHECK, 0L)
        set(value) = prefs.edit().putLong(KEY_LAST_CHECK, value).apply()

    fun isConfigured(): Boolean = owner.isNotBlank() && repo.isNotBlank()

    companion object {
        private const val KEY_OWNER = "github_owner"
        private const val KEY_REPO = "github_repo"
        private const val KEY_LAST_CHECK = "last_check_at"
    }
}
