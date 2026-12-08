package com.example.data.local

import android.content.Context

/** Clears credentials stored by old builds; authentication sessions are owned by Supabase SDK. */
class SessionManager(context: Context) {
    init {
        // Remove credentials saved by earlier builds that used app-owned token/password storage.
        context.getSharedPreferences(LEGACY_SESSION_PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
    }

    private companion object {
        const val LEGACY_SESSION_PREF_NAME = "parkflow_session_prefs"
    }
}
