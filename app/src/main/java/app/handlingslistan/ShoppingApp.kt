package app.handlingslistan

import android.app.Application
import app.handlingslistan.data.AppDatabase
import app.handlingslistan.data.AppPrefs
import app.handlingslistan.data.ShoppingRepository

class ShoppingApp : Application() {
    val prefs by lazy { AppPrefs(this) }
    val repository by lazy { ShoppingRepository(AppDatabase.build(this), prefs) }
}
