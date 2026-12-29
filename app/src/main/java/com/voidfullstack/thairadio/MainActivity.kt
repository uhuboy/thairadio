package com.voidfullstack.thairadio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.voidfullstack.thairadio.ui.ThaiRadioApp
import com.voidfullstack.thairadio.ui.theme.ThaiRadioTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ThaiRadioTheme {
                ThaiRadioApp()
            }
        }
    }
}
