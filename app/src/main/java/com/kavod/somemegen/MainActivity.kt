package com.kavod.somemegen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.kavod.somemegen.ui.SoMemeGenApp
import com.kavod.somemegen.ui.theme.SoMemeGenTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SoMemeGenTheme {
                SoMemeGenApp()
            }
        }
    }
}
