package com.hashibank.app.data

import android.content.Context

class AppPreferences(context: Context) {
  private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  fun getServerUrl(): String {
    val stored = prefs.getString(KEY_SERVER_URL, null)
    return stored?.let { UrlValidator.normalizeServerUrl(it) } ?: UrlValidator.DEFAULT_SERVER_URL
  }

  fun setServerUrl(url: String) {
    val normalized = UrlValidator.normalizeServerUrl(url) ?: UrlValidator.DEFAULT_SERVER_URL
    prefs.edit().putString(KEY_SERVER_URL, normalized).apply()
  }

  fun isDemoMode(): Boolean = prefs.getBoolean(KEY_DEMO_MODE, false)

  fun setDemoMode(enabled: Boolean) {
    prefs.edit().putBoolean(KEY_DEMO_MODE, enabled).apply()
  }

  companion object {
    private const val PREFS_NAME = "hashi_bank_prefs"
    private const val KEY_SERVER_URL = "server_url"
    private const val KEY_DEMO_MODE = "demo_mode"
  }
}
