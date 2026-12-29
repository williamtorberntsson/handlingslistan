package app.handlingslistan.data

import android.content.Context

class AppPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

    /** The most recently opened list. The app opens it directly on a fresh start. */
    var lastListId: Long?
        get() = prefs.getLong(KEY_LAST_LIST, -1L).takeIf { it >= 0 }
        set(value) {
            prefs.edit().apply {
                if (value == null) remove(KEY_LAST_LIST) else putLong(KEY_LAST_LIST, value)
            }.apply()
        }

    private companion object {
        const val KEY_LAST_LIST = "last_list_id"
    }
}
