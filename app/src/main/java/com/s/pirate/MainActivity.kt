package com.s.pirate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.s.pirate.ui.navigation.AppNavigation
import com.s.pirate.ui.theme.PirateTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as RssApplication

        setContent {
            val isDarkMode by app.userPreferences.isDarkMode.collectAsState(initial = false)
            PirateTheme(darkTheme = isDarkMode) {
                AppNavigation()
            }
        }
    }
}
