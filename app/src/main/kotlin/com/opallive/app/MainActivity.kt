package com.opallive.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.opallive.app.navigation.OpalAppShell
import com.opallive.core.designsystem.theme.OpalTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Main entry activity hosting the adaptive [OpalAppShell] (OB-301).
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OpalTheme {
                OpalAppShell()
            }
        }
    }
}
