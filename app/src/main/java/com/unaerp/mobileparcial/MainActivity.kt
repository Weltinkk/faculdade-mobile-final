package com.unaerp.mobileparcial

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.unaerp.mobileparcial.navigation.AppNavigation
import com.unaerp.mobileparcial.ui.theme.TreinoTheme

/** Única Activity do app: toda a navegação acontece dentro do Compose (Navigation 3). */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TreinoTheme {
                AppNavigation()
            }
        }
    }
}
