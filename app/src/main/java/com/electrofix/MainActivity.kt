package com.electrofix

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import androidx.core.view.WindowCompat
import com.electrofix.data.AppContainer
import com.electrofix.data.LocalAppContainer
import com.electrofix.navigation.ElectroFixNavGraph
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.electrofix.ui.theme.ElectroFixTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)

        val appContainer = AppContainer(applicationContext)

        setContent {
            val systemDark = isSystemInDarkTheme()
            var isDarkTheme by remember { mutableStateOf(systemDark) }

            CompositionLocalProvider(LocalAppContainer provides appContainer) {
                ElectroFixTheme(darkTheme = isDarkTheme) {
                    ElectroFixNavGraph(
                        isDarkTheme   = isDarkTheme,
                        onThemeToggle = { isDarkTheme = !isDarkTheme }
                    )
                }
            }
        }
    }
}
