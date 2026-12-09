package cz.nebezpecnelatky

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import cz.nebezpecnelatky.ui.AppRoot
import cz.nebezpecnelatky.ui.theme.HazardTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HazardTheme {
                AppRoot()
            }
        }
    }
}
