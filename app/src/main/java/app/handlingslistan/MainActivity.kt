package app.handlingslistan

import android.os.Bundle
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import app.handlingslistan.ui.AppNavigation
import app.handlingslistan.ui.AppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Light status bar icons, since every page has a green top bar.
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        super.onCreate(savedInstanceState)
        // On a fresh start, go straight to the most recently opened list. When the system
        // restores the activity (savedInstanceState != null) the navigation back stack
        // is restored instead, so the user ends up exactly where they left.
        val resumeListId = if (savedInstanceState == null) (application as ShoppingApp).prefs.lastListId else null
        setContent {
            AppTheme {
                AppNavigation(resumeListId)
            }
        }
    }
}
