package com.plant.lightlogger

import android.app.Activity
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.plant.lightlogger.app.LightLoggerApp
import com.plant.lightlogger.data.LightLoggerRepository
import com.plant.lightlogger.sensor.AmbientLightMonitor
import com.plant.lightlogger.ui.theme.LocalMeadowColors
import com.plant.lightlogger.ui.theme.WindowLightLoggerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = LightLoggerRepository(applicationContext)
        val lightMonitor = AmbientLightMonitor(applicationContext)

        setContent {
            val darkTheme = isSystemInDarkTheme()
            WindowLightLoggerTheme(darkTheme = darkTheme) {
                SystemBarsEffect(darkTheme = darkTheme)
                LightLoggerApp(
                    repository = repository,
                    monitor = lightMonitor,
                )
            }
        }
    }
}

/**
 * Paints the window background with the theme canvas so the status bar and gesture
 * areas never fall back to the platform (white) window background, and keeps the
 * system bar icons legible on that surface.
 */
@Composable
private fun SystemBarsEffect(darkTheme: Boolean) {
    val meadow = LocalMeadowColors.current
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.setBackgroundDrawable(ColorDrawable(meadow.canvas.toArgb()))
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }
}
