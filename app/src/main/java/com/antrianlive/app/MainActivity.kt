package com.antrianlive.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.antrianlive.app.ui.navigation.AntrianLiveRoot
import com.antrianlive.app.ui.theme.AntrianLiveTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AntrianLiveTheme {
                AntrianLiveRoot()
            }
        }
    }
}
