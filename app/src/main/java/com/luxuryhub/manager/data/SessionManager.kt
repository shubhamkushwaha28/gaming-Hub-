package com.luxuryhub.manager.data

import android.content.Context

class SessionManager(context: Context) {
    private val prefs = context.getSharedPreferences("luxury_hub_auth", Context.MODE_PRIVATE)

    fun login(username: String, password: String): Boolean {
        val role = when {
            username == "admin" && password == "admin" -> "ADMIN"
            username == "user" && password == "123" -> "USER"
            else -> return false
        }
        prefs.edit()
            .putBoolean("IS_LOGGED_IN", true)
            .putString("USERNAME", username)
            .putString("ROLE", role)
            .apply()
        return true
    }

    fun isLoggedIn(): Boolean = prefs.getBoolean("IS_LOGGED_IN", false)
    fun isAdmin(): Boolean = prefs.getString("ROLE", "USER") == "ADMIN"
    fun getUsername(): String = prefs.getString("USERNAME", "") ?: ""
    fun logout() { prefs.edit().clear().apply() }
}
