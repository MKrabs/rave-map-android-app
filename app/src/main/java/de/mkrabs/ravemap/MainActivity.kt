package de.mkrabs.ravemap

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import de.mkrabs.ravemap.ui.navigation.RaveMapApp
import de.mkrabs.ravemap.ui.theme.RaveMapTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RaveMapTheme {
                RaveMapApp(
                    appContainer = (application as RaveMapApplication).container
                )
            }
        }
    }
}
