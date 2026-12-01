package com.bolnu.localai.data

import android.content.Context

class PrivatePreferences(context: Context) {
    private val preferences = context.getSharedPreferences("local_ai_private", Context.MODE_PRIVATE)

    fun putMode(cloudEnabled: Boolean) {
        preferences.edit().putBoolean("cloud_mode", cloudEnabled).apply()
    }

    fun isCloudEnabled(): Boolean = preferences.getBoolean("cloud_mode", false)
}
