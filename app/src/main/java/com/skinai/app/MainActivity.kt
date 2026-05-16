package com.skinai.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.remember
import com.skinai.app.ui.nav.SkinAiNavHost
import com.skinai.app.ui.theme.SkinAiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val container = remember { (application as SkinAiApp).container }
            SkinAiTheme { SkinAiNavHost(container) }
        }
    }
}
