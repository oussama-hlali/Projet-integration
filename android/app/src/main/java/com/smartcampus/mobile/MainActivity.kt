package com.smartcampus.mobile

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartcampus.mobile.core.navigation.AppNavHost
import com.smartcampus.mobile.core.ui.components.WebBackground
import com.smartcampus.mobile.core.ui.theme.SmartCampusTheme
import com.smartcampus.mobile.core.util.LocalNotifier

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // Must be called before setContent so window insets & surface sync don't stall.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT,
            ),
            navigationBarStyle = SystemBarStyle.auto(
                AndroidColor.argb(0xE6, 0xF6, 0xF2, 0xEA),
                AndroidColor.argb(0x80, 0x0F, 0x0F, 0x11),
            ),
        )
        super.onCreate(savedInstanceState)

        val container = (application as SmartCampusApp).container

        // Intent explicite envoyé par la notification : on lit la route cible une seule fois.
        val initialTarget = intent.getStringExtra(LocalNotifier.EXTRA_TARGET)
        intent.removeExtra(LocalNotifier.EXTRA_TARGET)

        setContent {
            val themeMode by container.themeController.mode.collectAsStateWithLifecycle()
            LaunchedEffect(Unit) {
                container.themeController.load()
            }
            val darkTheme = when (themeMode) {
                "LIGHT" -> false
                "DARK" -> true
                else -> isSystemInDarkTheme()
            }

            val view = LocalView.current
            if (!view.isInEditMode) {
                SideEffect {
                    val controller = WindowCompat.getInsetsController(window, view)
                    controller.isAppearanceLightStatusBars = !darkTheme
                    controller.isAppearanceLightNavigationBars = !darkTheme
                }
            }

            SmartCampusTheme(darkTheme = darkTheme) {
                WebBackground {
                    AppNavHost(container = container, initialTarget = initialTarget)
                }
            }
        }
    }
}
